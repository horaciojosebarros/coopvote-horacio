package br.com.horacio.coopvote.dto.request;

import jakarta.validation.constraints.Min;

/**
 * Requisição para abertura de sessão.
 *
 * @author Horacio Barros
 */
public class AbrirSessaoRequest {

    @Min(value = 1, message = "A duração da sessão deve ser de pelo menos 1 segundo.")
    private Integer duracaoSegundos;

    public AbrirSessaoRequest() {
    }

    public Integer getDuracaoSegundos() {
        return duracaoSegundos;
    }

    public void setDuracaoSegundos(Integer duracaoSegundos) {
        this.duracaoSegundos = duracaoSegundos;
    }
}
