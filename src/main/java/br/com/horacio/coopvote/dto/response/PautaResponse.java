package br.com.horacio.coopvote.dto.response;

import java.time.LocalDateTime;

/**
 * Resposta de pauta.
 *
 * @author Horacio Barros
 */
public class PautaResponse {

    private Long id;
    private String titulo;
    private String descricao;
    private LocalDateTime createdAt;

    public PautaResponse() {
    }

    public PautaResponse(Long id, String titulo, String descricao, LocalDateTime createdAt) {
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
