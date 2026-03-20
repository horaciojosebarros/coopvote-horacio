package br.com.horacio.coopvote.controller;

import br.com.horacio.coopvote.dto.request.CriarPautaRequest;
import br.com.horacio.coopvote.dto.response.PautaResponse;
import br.com.horacio.coopvote.service.PautaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST de pautas.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@RestController
@RequestMapping("/api/v1/pautas")
public class PautaController {

    private final PautaService pautaService;

    public PautaController(PautaService pautaService) {
        this.pautaService = pautaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PautaResponse criar(@Valid @RequestBody CriarPautaRequest request) {
        return pautaService.criarPauta(request);
    }

    @GetMapping
    public java.util.List<PautaResponse> listar() {
        return pautaService.listarPautas();
    }

    @GetMapping("/{id}")
    public PautaResponse buscar(@PathVariable Long id) {
        return pautaService.buscarPauta(id);
    }
}
