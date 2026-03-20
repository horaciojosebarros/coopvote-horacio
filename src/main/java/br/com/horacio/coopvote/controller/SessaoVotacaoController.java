package br.com.horacio.coopvote.controller;

import br.com.horacio.coopvote.dto.request.AbrirSessaoRequest;
import br.com.horacio.coopvote.dto.response.SessaoResponse;
import br.com.horacio.coopvote.service.SessaoVotacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST de sessões de votação.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@RestController
@RequestMapping("/api/v1/pautas/{pautaId}/sessao")
public class SessaoVotacaoController {

    private final SessaoVotacaoService sessaoVotacaoService;

    public SessaoVotacaoController(SessaoVotacaoService sessaoVotacaoService) {
        this.sessaoVotacaoService = sessaoVotacaoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessaoResponse abrir(@PathVariable Long pautaId,
                                @Valid @RequestBody(required = false) AbrirSessaoRequest request) {
        return sessaoVotacaoService.abrirSessao(pautaId, request);
    }

    @GetMapping
    public SessaoResponse consultar(@PathVariable Long pautaId) {
        return sessaoVotacaoService.consultarSessao(pautaId);
    }
}
