package br.com.horacio.coopvote.service;

import br.com.horacio.coopvote.domain.entity.Pauta;
import br.com.horacio.coopvote.domain.repository.PautaRepository;
import br.com.horacio.coopvote.dto.request.CriarPautaRequest;
import br.com.horacio.coopvote.dto.response.PautaResponse;
import br.com.horacio.coopvote.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários do serviço de pauta.
 *
 * @author Horacio Barros
 */
@ExtendWith(MockitoExtension.class)
class PautaServiceTest {

    @Mock
    private PautaRepository pautaRepository;

    @InjectMocks
    private PautaService pautaService;

    @Test
    void deveCriarPautaComSucesso() {
        CriarPautaRequest request = new CriarPautaRequest();
        request.setTitulo("Aprovação do orçamento anual");
        request.setDescricao("Deliberação do orçamento de 2026");

        when(pautaRepository.save(any(Pauta.class))).thenAnswer(invocation -> {
            Pauta pauta = invocation.getArgument(0);
            pauta.setId(1L);
            return pauta;
        });

        LocalDateTime antes = LocalDateTime.now();
        PautaResponse response = pautaService.criarPauta(request);
        LocalDateTime depois = LocalDateTime.now();

        ArgumentCaptor<Pauta> captor = ArgumentCaptor.forClass(Pauta.class);
        verify(pautaRepository).save(captor.capture());
        Pauta pautaSalva = captor.getValue();

        assertEquals("Aprovação do orçamento anual", pautaSalva.getTitulo());
        assertEquals("Deliberação do orçamento de 2026", pautaSalva.getDescricao());
        assertNotNull(pautaSalva.getCreatedAt());
        assertFalse(pautaSalva.getCreatedAt().isBefore(antes));
        assertFalse(pautaSalva.getCreatedAt().isAfter(depois));

        assertEquals(1L, response.getId());
        assertEquals("Aprovação do orçamento anual", response.getTitulo());
        assertEquals("Deliberação do orçamento de 2026", response.getDescricao());
        assertNotNull(response.getCreatedAt());
    }

    @Test
    void deveListarPautasMapeandoParaResponse() {
        Pauta pauta1 = new Pauta("Pauta 1", "Descrição 1", LocalDateTime.of(2026, 3, 20, 10, 0));
        pauta1.setId(1L);
        Pauta pauta2 = new Pauta("Pauta 2", "Descrição 2", LocalDateTime.of(2026, 3, 20, 11, 0));
        pauta2.setId(2L);

        when(pautaRepository.findAll()).thenReturn(List.of(pauta1, pauta2));

        List<PautaResponse> responses = pautaService.listarPautas();

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).getId());
        assertEquals("Pauta 1", responses.get(0).getTitulo());
        assertEquals(2L, responses.get(1).getId());
        assertEquals("Pauta 2", responses.get(1).getTitulo());
        verify(pautaRepository).findAll();
    }

    @Test
    void deveBuscarPautaPorId() {
        Pauta pauta = new Pauta("Pauta teste", "Descrição teste", LocalDateTime.of(2026, 3, 20, 12, 0));
        pauta.setId(10L);
        when(pautaRepository.findById(10L)).thenReturn(Optional.of(pauta));

        PautaResponse response = pautaService.buscarPauta(10L);

        assertEquals(10L, response.getId());
        assertEquals("Pauta teste", response.getTitulo());
        assertEquals("Descrição teste", response.getDescricao());
    }

    @Test
    void deveLancarExcecaoQuandoPautaNaoEncontrada() {
        when(pautaRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> pautaService.buscarEntidade(99L));

        assertEquals("Pauta não encontrada para o id 99.", exception.getMessage());
        verify(pautaRepository).findById(99L);
    }
}
