package br.com.horacio.coopvote.controller;

import br.com.horacio.coopvote.dto.request.RegistrarVotoRequest;
import br.com.horacio.coopvote.dto.response.ResultadoVotacaoResponse;
import br.com.horacio.coopvote.dto.response.VotoResponse;
import br.com.horacio.coopvote.service.VotoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST de votos.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@RestController
@RequestMapping("/api/v1/pautas/{pautaId}")
public class VotoController {

    private final VotoService votoService;

    public VotoController(VotoService votoService) {
        this.votoService = votoService;
    }

    @PostMapping("/votos")
    @ResponseStatus(HttpStatus.CREATED)
    public VotoResponse votar(@PathVariable Long pautaId, @Valid @RequestBody RegistrarVotoRequest request) {
        return votoService.registrarVoto(pautaId, request);
    }

    @GetMapping("/resultado")
    public ResultadoVotacaoResponse resultado(@PathVariable Long pautaId) {
        return votoService.consultarResultado(pautaId);
    }
}
