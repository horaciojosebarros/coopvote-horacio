package br.com.horacio.coopvote.dto.response;

import br.com.horacio.coopvote.domain.enums.OpcaoVoto;

import java.time.LocalDateTime;

/**
 * Resposta de voto registrado.
 *
 * @author Horacio Barros
 */
public class VotoResponse {

    private Long id;
    private Long pautaId;
    private Long sessaoId;
    private String associadoId;
    private String cpf;
    private OpcaoVoto voto;
    private LocalDateTime votadoEm;

    public VotoResponse() {
    }

    public VotoResponse(Long id, Long pautaId, Long sessaoId, String associadoId, String cpf, OpcaoVoto voto, LocalDateTime votadoEm) {
        this.id = id;
        this.pautaId = pautaId;
        this.sessaoId = sessaoId;
        this.associadoId = associadoId;
        this.cpf = cpf;
        this.voto = voto;
        this.votadoEm = votadoEm;
    }

    public Long getId() {
        return id;
    }

    public Long getPautaId() {
        return pautaId;
    }

    public Long getSessaoId() {
        return sessaoId;
    }

    public String getAssociadoId() {
        return associadoId;
    }

    public String getCpf() {
        return cpf;
    }

    public OpcaoVoto getVoto() {
        return voto;
    }

    public LocalDateTime getVotadoEm() {
        return votadoEm;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setPautaId(Long pautaId) {
        this.pautaId = pautaId;
    }

    public void setSessaoId(Long sessaoId) {
        this.sessaoId = sessaoId;
    }

    public void setAssociadoId(String associadoId) {
        this.associadoId = associadoId;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public void setVoto(OpcaoVoto voto) {
        this.voto = voto;
    }

    public void setVotadoEm(LocalDateTime votadoEm) {
        this.votadoEm = votadoEm;
    }
}
