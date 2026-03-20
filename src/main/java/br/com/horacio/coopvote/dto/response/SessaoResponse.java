package br.com.horacio.coopvote.dto.response;

import br.com.horacio.coopvote.domain.enums.StatusSessao;

import java.time.LocalDateTime;

/**
 * Resposta de sessão.
 *
 * @author Horacio Barros
 */
public class SessaoResponse {

    private Long id;
    private Long pautaId;
    private StatusSessao status;
    private LocalDateTime abertaEm;
    private LocalDateTime fechaEm;
    private long duracaoSegundos;

    public SessaoResponse() {
    }

    public SessaoResponse(Long id, Long pautaId, StatusSessao status, LocalDateTime abertaEm, LocalDateTime fechaEm, long duracaoSegundos) {
        this.id = id;
        this.pautaId = pautaId;
        this.status = status;
        this.abertaEm = abertaEm;
        this.fechaEm = fechaEm;
        this.duracaoSegundos = duracaoSegundos;
    }

    public Long getId() {
        return id;
    }

    public Long getPautaId() {
        return pautaId;
    }

    public StatusSessao getStatus() {
        return status;
    }

    public LocalDateTime getAbertaEm() {
        return abertaEm;
    }

    public LocalDateTime getFechaEm() {
        return fechaEm;
    }

    public long getDuracaoSegundos() {
        return duracaoSegundos;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setPautaId(Long pautaId) {
        this.pautaId = pautaId;
    }

    public void setStatus(StatusSessao status) {
        this.status = status;
    }

    public void setAbertaEm(LocalDateTime abertaEm) {
        this.abertaEm = abertaEm;
    }

    public void setFechaEm(LocalDateTime fechaEm) {
        this.fechaEm = fechaEm;
    }

    public void setDuracaoSegundos(long duracaoSegundos) {
        this.duracaoSegundos = duracaoSegundos;
    }
}
