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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração do fluxo de pauta e sessão.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PautaSessaoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void deveCriarPautaEAbrirSessaoComDuracaoPadrao() throws Exception {
        String pautaBody = "{\"titulo\":\"Pauta de teste\",\"descricao\":\"Descrição\"}";

        String pautaResponse = mockMvc.perform(post("/api/v1/pautas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pautaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo", is("Pauta de teste")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode pautaJson = objectMapper.readTree(pautaResponse);
        long pautaId = pautaJson.get("id").asLong();

        mockMvc.perform(post("/api/v1/pautas/{id}/sessao", pautaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pautaId", is((int) pautaId)))
                .andExpect(jsonPath("$.duracaoSegundos", is(60)));
    }
}
