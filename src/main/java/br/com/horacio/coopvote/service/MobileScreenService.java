package br.com.horacio.coopvote.service;

import br.com.horacio.coopvote.domain.enums.TipoCampo;
import br.com.horacio.coopvote.domain.enums.TipoTela;
import br.com.horacio.coopvote.dto.mobile.MobileActionResponse;
import br.com.horacio.coopvote.dto.mobile.MobileFieldResponse;
import br.com.horacio.coopvote.dto.mobile.MobileScreenResponse;
import br.com.horacio.coopvote.dto.mobile.MobileSelectionOptionResponse;
import br.com.horacio.coopvote.dto.response.PautaResponse;
import br.com.horacio.coopvote.dto.response.ResultadoVotacaoResponse;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Serviço que monta as telas JSON consumidas pelo aplicativo mobile.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Service
public class MobileScreenService {

    private final PautaService pautaService;
    private final VotoService votoService;

    public MobileScreenService(PautaService pautaService, VotoService votoService) {
        this.pautaService = pautaService;
        this.votoService = votoService;
    }

    public MobileScreenResponse home() {
        MobileScreenResponse response = new MobileScreenResponse(TipoTela.SELECAO, "CoopVote Home", "Escolha uma operação.");
        response.getOpcoes().add(new MobileSelectionOptionResponse(
                "Cadastrar nova pauta",
                action("Abrir formulário", "GET", "/api/v1/mobile/screens/pauta/nova", Map.of())
        ));
        response.getOpcoes().add(new MobileSelectionOptionResponse(
                "Abrir sessão para uma pauta",
                action("Listar pautas", "GET", "/api/v1/mobile/screens/pautas/abrir-sessao", Map.of())
        ));
        response.getOpcoes().add(new MobileSelectionOptionResponse(
                "Votar em uma pauta",
                action("Listar pautas para voto", "GET", "/api/v1/mobile/screens/pautas/votar", Map.of())
        ));
        return response;
    }

    public MobileScreenResponse formNovaPauta() {
        MobileScreenResponse response = new MobileScreenResponse(TipoTela.FORMULARIO, "Nova pauta", "Preencha os dados da pauta.");
        response.getItens().add(new MobileFieldResponse("titulo", TipoCampo.TEXTO, "Título da pauta", true));
        response.getItens().add(new MobileFieldResponse("descricao", TipoCampo.TEXTO_LONGO, "Descrição", false));
        response.getAcoes().add(action("Cadastrar", "POST", "/api/v1/pautas", Map.of()));
        return response;
    }

    public MobileScreenResponse screenAbrirSessao() {
        MobileScreenResponse response = new MobileScreenResponse(TipoTela.SELECAO, "Abrir sessão", "Selecione a pauta desejada.");
        List<PautaResponse> pautas = pautaService.listarPautas();
        for (PautaResponse pauta : pautas) {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("duracaoSegundos", 60);
            response.getOpcoes().add(new MobileSelectionOptionResponse(
                    pauta.getId() + " - " + pauta.getTitulo(),
                    action("Abrir sessão", "POST", "/api/v1/pautas/" + pauta.getId() + "/sessao", body)
            ));
        }
        return response;
    }

    public MobileScreenResponse screenSelecionarPautaParaVoto() {
        MobileScreenResponse response = new MobileScreenResponse(TipoTela.SELECAO, "Escolha uma pauta para votar", "Selecione a pauta.");
        List<PautaResponse> pautas = pautaService.listarPautas();
        for (PautaResponse pauta : pautas) {
            response.getOpcoes().add(new MobileSelectionOptionResponse(
                    pauta.getId() + " - " + pauta.getTitulo(),
                    action("Abrir tela de voto", "GET", "/api/v1/mobile/screens/pautas/" + pauta.getId() + "/votar", Map.of("pautaId", pauta.getId()))
            ));
        }
        return response;
    }

    public MobileScreenResponse screenVoto(Long pautaId) {
        PautaResponse pauta = pautaService.buscarPauta(pautaId);
        MobileScreenResponse response = new MobileScreenResponse(TipoTela.FORMULARIO, "Votar na pauta", pauta.getTitulo());
        response.getItens().add(new MobileFieldResponse("associadoId", TipoCampo.TEXTO, "Identificador do associado", true));
        response.getItens().add(new MobileFieldResponse("cpf", TipoCampo.TEXTO, "CPF com 11 dígitos", true));
        response.getItens().add(new MobileFieldResponse("voto", TipoCampo.SELECAO, "SIM ou NAO", true));
        response.getAcoes().add(action("Registrar voto", "POST", "/api/v1/pautas/" + pautaId + "/votos", Map.of()));
        return response;
    }

    public MobileScreenResponse screenResultado(Long pautaId) {
        ResultadoVotacaoResponse resultado = votoService.consultarResultado(pautaId);
        MobileScreenResponse response = new MobileScreenResponse(TipoTela.SELECAO, "Resultado da pauta", resultado.getTitulo());
        response.getOpcoes().add(new MobileSelectionOptionResponse(
                "Status da sessão: " + resultado.getStatusSessao(),
                action("Consultar sessão", "GET", "/api/v1/pautas/" + pautaId + "/sessao", Map.of())
        ));
        response.getOpcoes().add(new MobileSelectionOptionResponse(
                "Total SIM: " + resultado.getTotalSim(),
                action("Consultar resultado", "GET", "/api/v1/pautas/" + pautaId + "/resultado", Map.of())
        ));
        response.getOpcoes().add(new MobileSelectionOptionResponse(
                "Total NAO: " + resultado.getTotalNao(),
                action("Consultar resultado", "GET", "/api/v1/pautas/" + pautaId + "/resultado", Map.of())
        ));
        response.getOpcoes().add(new MobileSelectionOptionResponse(
                "Resultado final: " + resultado.getResultado(),
                action("Consultar resultado", "GET", "/api/v1/pautas/" + pautaId + "/resultado", Map.of())
        ));
        return response;
    }

    private MobileActionResponse action(String label, String method, String url, Map<String, Object> body) {
        return new MobileActionResponse(label, method, url, body);
    }
}
