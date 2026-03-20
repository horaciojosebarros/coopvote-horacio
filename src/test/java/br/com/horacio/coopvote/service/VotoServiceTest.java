package br.com.horacio.coopvote.service;

import br.com.horacio.coopvote.client.AssociadoVotingPermissionGateway;
import br.com.horacio.coopvote.client.dto.VotingPermissionResponse;
import br.com.horacio.coopvote.domain.entity.Pauta;
import br.com.horacio.coopvote.domain.entity.SessaoVotacao;
import br.com.horacio.coopvote.domain.entity.Voto;
import br.com.horacio.coopvote.domain.enums.OpcaoVoto;
import br.com.horacio.coopvote.domain.enums.ResultadoVotacao;
import br.com.horacio.coopvote.domain.enums.StatusSessao;
import br.com.horacio.coopvote.domain.enums.VotingPermissionStatus;
import br.com.horacio.coopvote.domain.repository.VotoRepository;
import br.com.horacio.coopvote.dto.request.RegistrarVotoRequest;
import br.com.horacio.coopvote.dto.response.ResultadoVotacaoResponse;
import br.com.horacio.coopvote.dto.response.VotoResponse;
import br.com.horacio.coopvote.exception.DuplicateVoteException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários do serviço de votos.
 *
 * @author Horacio Barros
 */
@ExtendWith(MockitoExtension.class)
class VotoServiceTest {

    @Mock
    private VotoRepository votoRepository;

    @Mock
    private PautaService pautaService;

    @Mock
    private SessaoVotacaoService sessaoVotacaoService;

    @Mock
    private AssociadoVotingPermissionGateway associadoVotingPermissionGateway;

    @InjectMocks
    private VotoService votoService;

    @Test
    void deveRegistrarVotoComSucesso() {
        Pauta pauta = pauta(1L, "Pauta 1");
        SessaoVotacao sessao = sessao(10L, pauta, StatusSessao.ABERTA);
        RegistrarVotoRequest request = request("assoc-1", "12345678901", OpcaoVoto.SIM);

        when(pautaService.buscarEntidade(1L)).thenReturn(pauta);
        when(sessaoVotacaoService.buscarSessaoAbertaParaPauta(1L)).thenReturn(sessao);
        when(votoRepository.existsByPautaIdAndAssociadoId(1L, "assoc-1")).thenReturn(false);
        when(associadoVotingPermissionGateway.validate("12345678901"))
                .thenReturn(new VotingPermissionResponse(VotingPermissionStatus.ABLE_TO_VOTE));
        when(votoRepository.save(any(Voto.class))).thenAnswer(invocation -> {
            Voto voto = invocation.getArgument(0);
            voto.setId(100L);
            return voto;
        });

        LocalDateTime antes = LocalDateTime.now();
        VotoResponse response = votoService.registrarVoto(1L, request);
        LocalDateTime depois = LocalDateTime.now();

        ArgumentCaptor<Voto> captor = ArgumentCaptor.forClass(Voto.class);
        verify(votoRepository).save(captor.capture());
        Voto votoSalvo = captor.getValue();

        assertEquals("assoc-1", votoSalvo.getAssociadoId());
        assertEquals("12345678901", votoSalvo.getCpf());
        assertEquals(OpcaoVoto.SIM, votoSalvo.getOpcao());
        assertNotNull(votoSalvo.getVotadoEm());
        assertFalse(votoSalvo.getVotadoEm().isBefore(antes));
        assertFalse(votoSalvo.getVotadoEm().isAfter(depois));

        assertEquals(100L, response.getId());
        assertEquals(1L, response.getPautaId());
        assertEquals(10L, response.getSessaoId());
        assertEquals(OpcaoVoto.SIM, response.getVoto());
        verify(associadoVotingPermissionGateway).validate("12345678901");
    }

    @Test
    void naoDeveRegistrarVotoDuplicadoQuandoAssociadoJaVotou() {
        Pauta pauta = pauta(2L, "Pauta 2");
        SessaoVotacao sessao = sessao(20L, pauta, StatusSessao.ABERTA);
        RegistrarVotoRequest request = request("assoc-2", "22222222222", OpcaoVoto.NAO);

        when(pautaService.buscarEntidade(2L)).thenReturn(pauta);
        when(sessaoVotacaoService.buscarSessaoAbertaParaPauta(2L)).thenReturn(sessao);
        when(votoRepository.existsByPautaIdAndAssociadoId(2L, "assoc-2")).thenReturn(true);

        DuplicateVoteException exception = assertThrows(DuplicateVoteException.class,
                () -> votoService.registrarVoto(2L, request));

        assertEquals("O associado já votou nesta pauta.", exception.getMessage());
        verify(associadoVotingPermissionGateway, never()).validate(anyString());
        verify(votoRepository, never()).save(any(Voto.class));
    }

    @Test
    void deveTraduzirViolacaoDeIntegridadeEmDuplicateVoteException() {
        Pauta pauta = pauta(3L, "Pauta 3");
        SessaoVotacao sessao = sessao(30L, pauta, StatusSessao.ABERTA);
        RegistrarVotoRequest request = request("assoc-3", "33333333333", OpcaoVoto.SIM);

        when(pautaService.buscarEntidade(3L)).thenReturn(pauta);
        when(sessaoVotacaoService.buscarSessaoAbertaParaPauta(3L)).thenReturn(sessao);
        when(votoRepository.existsByPautaIdAndAssociadoId(3L, "assoc-3")).thenReturn(false);
        when(associadoVotingPermissionGateway.validate("33333333333"))
                .thenReturn(new VotingPermissionResponse(VotingPermissionStatus.ABLE_TO_VOTE));
        when(votoRepository.save(any(Voto.class))).thenThrow(new DataIntegrityViolationException("duplicado"));

        DuplicateVoteException exception = assertThrows(DuplicateVoteException.class,
                () -> votoService.registrarVoto(3L, request));

        assertEquals("O associado já votou nesta pauta.", exception.getMessage());
    }

    @Test
    void deveRetornarResultadoAprovadaQuandoTotalSimForMaior() {
        Pauta pauta = pauta(4L, "Pauta Aprovada");
        SessaoVotacao sessao = sessao(40L, pauta, StatusSessao.ENCERRADA);

        when(pautaService.buscarEntidade(4L)).thenReturn(pauta);
        when(sessaoVotacaoService.buscarUltimaSessaoDaPauta(4L)).thenReturn(sessao);
        when(votoRepository.countByPautaIdAndOpcao(4L, OpcaoVoto.SIM)).thenReturn(8L);
        when(votoRepository.countByPautaIdAndOpcao(4L, OpcaoVoto.NAO)).thenReturn(3L);

        ResultadoVotacaoResponse response = votoService.consultarResultado(4L);

        assertEquals(8L, response.getTotalSim());
        assertEquals(3L, response.getTotalNao());
        assertEquals(11L, response.getTotalVotos());
        assertEquals(ResultadoVotacao.APROVADA, response.getResultado());
        assertEquals(StatusSessao.ENCERRADA, response.getStatusSessao());
    }

    @Test
    void deveRetornarResultadoEmpateQuandoTotaisForemIguais() {
        Pauta pauta = pauta(5L, "Pauta Empatada");
        SessaoVotacao sessao = sessao(50L, pauta, StatusSessao.ENCERRADA);

        when(pautaService.buscarEntidade(5L)).thenReturn(pauta);
        when(sessaoVotacaoService.buscarUltimaSessaoDaPauta(5L)).thenReturn(sessao);
        when(votoRepository.countByPautaIdAndOpcao(5L, OpcaoVoto.SIM)).thenReturn(4L);
        when(votoRepository.countByPautaIdAndOpcao(5L, OpcaoVoto.NAO)).thenReturn(4L);

        ResultadoVotacaoResponse response = votoService.consultarResultado(5L);

        assertEquals(8L, response.getTotalVotos());
        assertEquals(ResultadoVotacao.EMPATE, response.getResultado());
    }

    private RegistrarVotoRequest request(String associadoId, String cpf, OpcaoVoto opcaoVoto) {
        RegistrarVotoRequest request = new RegistrarVotoRequest();
        request.setAssociadoId(associadoId);
        request.setCpf(cpf);
        request.setVoto(opcaoVoto);
        return request;
    }

    private Pauta pauta(Long id, String titulo) {
        Pauta pauta = new Pauta(titulo, "Descrição " + titulo, LocalDateTime.now());
        pauta.setId(id);
        return pauta;
    }

    private SessaoVotacao sessao(Long id, Pauta pauta, StatusSessao status) {
        SessaoVotacao sessao = new SessaoVotacao(
                pauta,
                LocalDateTime.now().minusMinutes(1),
                LocalDateTime.now().plusMinutes(1),
                status
        );
        sessao.setId(id);
        return sessao;
    }
}
