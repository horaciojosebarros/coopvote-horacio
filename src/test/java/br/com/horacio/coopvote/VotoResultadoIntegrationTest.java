package br.com.horacio.coopvote;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração do fluxo de voto e resultado.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VotoResultadoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveRegistrarVotoEApurarResultado() throws Exception {
        long pautaId = criarPauta("Pauta votação");
        abrirSessao(pautaId);

        String votoBody = "{\"associadoId\":\"assoc-001\",\"cpf\":\"52998224725\",\"voto\":\"SIM\"}";

        mockMvc.perform(post("/api/v1/pautas/{id}/votos", pautaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(votoBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.associadoId", is("assoc-001")))
                .andExpect(jsonPath("$.voto", is("SIM")));

        mockMvc.perform(get("/api/v1/pautas/{id}/resultado", pautaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSim", is(1)))
                .andExpect(jsonPath("$.totalNao", is(0)))
                .andExpect(jsonPath("$.resultado", is("APROVADA")));
    }

    @Test
    void deveImpedirVotoDuplicado() throws Exception {
        long pautaId = criarPauta("Pauta duplicidade");
        abrirSessao(pautaId);

        String votoBody = "{\"associadoId\":\"assoc-002\",\"cpf\":\"52998224725\",\"voto\":\"NAO\"}";

        mockMvc.perform(post("/api/v1/pautas/{id}/votos", pautaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(votoBody))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/pautas/{id}/votos", pautaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(votoBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", is("O associado já votou nesta pauta.")));
    }

    private long criarPauta(String titulo) throws Exception {
        String pautaBody = "{\"titulo\":\"" + titulo + "\",\"descricao\":\"Descrição\"}";
        String pautaResponse = mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pautaBody))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode jsonNode = objectMapper.readTree(pautaResponse);
        return jsonNode.get("id").asLong();
    }

    private void abrirSessao(long pautaId) throws Exception {
        mockMvc.perform(post("/api/v1/pautas/{id}/sessao", pautaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"duracaoSegundos\":120}"))
                .andExpect(status().isCreated());
    }
}
