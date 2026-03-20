package br.com.horacio.coopvote.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Requisição para criação de pauta.
 *
 * @author Horacio Barros
 */
public class CriarPautaRequest {

    @NotBlank(message = "O título da pauta é obrigatório.")
    @Size(max = 180, message = "O título deve ter no máximo 180 caracteres.")
    private String titulo;

    @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
    private String descricao;

    public CriarPautaRequest() {
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
