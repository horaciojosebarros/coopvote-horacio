package br.com.horacio.coopvote.controller.mobile;

import br.com.horacio.coopvote.dto.mobile.MobileScreenResponse;
import br.com.horacio.coopvote.service.MobileScreenService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller REST de telas consumidas pelo cliente mobile.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@RestController
@RequestMapping("/api/v1/mobile")
public class MobileScreenController {

    private final MobileScreenService mobileScreenService;

    public MobileScreenController(MobileScreenService mobileScreenService) {
        this.mobileScreenService = mobileScreenService;
    }

    @GetMapping("/home")
    public MobileScreenResponse home() {
        return mobileScreenService.home();
    }

    @GetMapping("/screens/pauta/nova")
    public MobileScreenResponse novaPauta() {
        return mobileScreenService.formNovaPauta();
    }

    @GetMapping("/screens/pautas/abrir-sessao")
    public MobileScreenResponse abrirSessao() {
        return mobileScreenService.screenAbrirSessao();
    }

    @GetMapping("/screens/pautas/votar")
    public MobileScreenResponse selecionarPautaParaVotar() {
        return mobileScreenService.screenSelecionarPautaParaVoto();
    }

    @GetMapping("/screens/pautas/{pautaId}/votar")
    public MobileScreenResponse votar(@PathVariable Long pautaId) {
        return mobileScreenService.screenVoto(pautaId);
    }

    @GetMapping("/screens/pautas/{pautaId}/resultado")
    public MobileScreenResponse resultado(@PathVariable Long pautaId) {
        return mobileScreenService.screenResultado(pautaId);
    }
}
