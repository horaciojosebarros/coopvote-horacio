package br.com.horacio.coopvote.service;

import br.com.horacio.coopvote.domain.entity.Pauta;
import br.com.horacio.coopvote.domain.entity.SessaoVotacao;
import br.com.horacio.coopvote.domain.enums.StatusSessao;
import br.com.horacio.coopvote.domain.repository.SessaoVotacaoRepository;
import br.com.horacio.coopvote.dto.request.AbrirSessaoRequest;
import br.com.horacio.coopvote.dto.response.SessaoResponse;
import br.com.horacio.coopvote.exception.ClosedSessionException;
import br.com.horacio.coopvote.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários do serviço de sessão de votação.
 *
 * @author Horacio Barros
 */
@ExtendWith(MockitoExtension.class)
class SessaoVotacaoServiceTest {

    @Mock
    private SessaoVotacaoRepository sessaoVotacaoRepository;

    @Mock
    private PautaService pautaService;

    @InjectMocks
    private SessaoVotacaoService sessaoVotacaoService;

    @Test
    void deveAbrirSessaoComDuracaoPadraoQuandoRequestForNulo() {
        Pauta pauta = pauta(1L);
        when(pautaService.buscarEntidade(1L)).thenReturn(pauta);
        when(sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(1L)).thenReturn(Optional.empty());
        when(sessaoVotacaoRepository.save(any(SessaoVotacao.class))).thenAnswer(invocation -> {
            SessaoVotacao sessao = invocation.getArgument(0);
            sessao.setId(10L);
            return sessao;
        });

        SessaoResponse response = sessaoVotacaoService.abrirSessao(1L, null);

        ArgumentCaptor<SessaoVotacao> captor = ArgumentCaptor.forClass(SessaoVotacao.class);
        verify(sessaoVotacaoRepository).save(captor.capture());
        SessaoVotacao sessaoSalva = captor.getValue();

        assertEquals(StatusSessao.ABERTA, sessaoSalva.getStatus());
        assertEquals(60L, response.getDuracaoSegundos());
        assertEquals(60L, java.time.Duration.between(sessaoSalva.getAbertaEm(), sessaoSalva.getFechaEm()).getSeconds());
        assertEquals(10L, response.getId());
        assertEquals(1L, response.getPautaId());
    }

    @Test
    void deveAbrirSessaoComDuracaoInformada() {
        Pauta pauta = pauta(2L);
        AbrirSessaoRequest request = new AbrirSessaoRequest();
        request.setDuracaoSegundos(120);

        when(pautaService.buscarEntidade(2L)).thenReturn(pauta);
        when(sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(2L)).thenReturn(Optional.empty());
        when(sessaoVotacaoRepository.save(any(SessaoVotacao.class))).thenAnswer(invocation -> {
            SessaoVotacao sessao = invocation.getArgument(0);
            sessao.setId(20L);
            return sessao;
        });

        SessaoResponse response = sessaoVotacaoService.abrirSessao(2L, request);

        assertEquals(120L, response.getDuracaoSegundos());
        assertEquals(StatusSessao.ABERTA, response.getStatus());
        verify(sessaoVotacaoRepository).save(any(SessaoVotacao.class));
    }

    @Test
    void naoDeveAbrirNovaSessaoQuandoJaExisteSessaoAberta() {
        Pauta pauta = pauta(3L);
        AbrirSessaoRequest request = new AbrirSessaoRequest();
        request.setDuracaoSegundos(30);

        SessaoVotacao sessaoAberta = new SessaoVotacao(
                pauta,
                LocalDateTime.now().minusSeconds(5),
                LocalDateTime.now().plusSeconds(25),
                StatusSessao.ABERTA
        );

        when(pautaService.buscarEntidade(3L)).thenReturn(pauta);
        when(sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(3L)).thenReturn(Optional.of(sessaoAberta));

        ClosedSessionException exception = assertThrows(ClosedSessionException.class,
                () -> sessaoVotacaoService.abrirSessao(3L, request));

        assertEquals("Já existe uma sessão aberta para a pauta 3.", exception.getMessage());
        verify(sessaoVotacaoRepository, never()).save(any(SessaoVotacao.class));
    }

    @Test
    void deveConsultarSessaoEEncerrarAutomaticamenteQuandoExpirada() {
        Pauta pauta = pauta(4L);
        SessaoVotacao sessaoExpirada = new SessaoVotacao(
                pauta,
                LocalDateTime.now().minusMinutes(2),
                LocalDateTime.now().minusSeconds(5),
                StatusSessao.ABERTA
        );
        sessaoExpirada.setId(40L);

        when(sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(4L)).thenReturn(Optional.of(sessaoExpirada));
        when(sessaoVotacaoRepository.save(any(SessaoVotacao.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SessaoResponse response = sessaoVotacaoService.consultarSessao(4L);

        assertEquals(StatusSessao.ENCERRADA, response.getStatus());
        assertEquals(StatusSessao.ENCERRADA, sessaoExpirada.getStatus());
        verify(sessaoVotacaoRepository).save(sessaoExpirada);
    }

    @Test
    void deveLancarExcecaoQuandoNaoExistirSessaoParaConsultar() {
        when(sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> sessaoVotacaoService.consultarSessao(99L));

        assertEquals("Nenhuma sessão foi encontrada para a pauta 99.", exception.getMessage());
    }

    @Test
    void deveLancarExcecaoAoBuscarSessaoAbertaQuandoUltimaSessaoEstiverEncerrada() {
        Pauta pauta = pauta(5L);
        SessaoVotacao sessaoEncerrada = new SessaoVotacao(
                pauta,
                LocalDateTime.now().minusMinutes(3),
                LocalDateTime.now().minusMinutes(2),
                StatusSessao.ENCERRADA
        );

        when(sessaoVotacaoRepository.findTopByPautaIdOrderByAbertaEmDesc(5L)).thenReturn(Optional.of(sessaoEncerrada));

        ClosedSessionException exception = assertThrows(ClosedSessionException.class,
                () -> sessaoVotacaoService.buscarSessaoAbertaParaPauta(5L));

        assertEquals("A sessão da pauta 5 está encerrada.", exception.getMessage());
    }

    private Pauta pauta(Long id) {
        Pauta pauta = new Pauta("Pauta " + id, "Descrição " + id, LocalDateTime.now());
        pauta.setId(id);
        return pauta;
    }
}
