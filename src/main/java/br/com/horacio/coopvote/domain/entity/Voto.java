package br.com.horacio.coopvote.domain.entity;

import br.com.horacio.coopvote.domain.enums.OpcaoVoto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * Entidade de voto.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Entity
@Table(name = "voto", uniqueConstraints = {
        @UniqueConstraint(name = "uk_voto_pauta_associado", columnNames = {"pauta_id", "associado_id"})
})
public class Voto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pauta_id", nullable = false)
    private Pauta pauta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sessao_id", nullable = false)
    private SessaoVotacao sessao;

    @Column(name = "associado_id", nullable = false, length = 120)
    private String associadoId;

    @Column(nullable = false, length = 11)
    private String cpf;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private OpcaoVoto opcao;

    @Column(name = "votado_em", nullable = false)
    private LocalDateTime votadoEm;

    public Voto() {
    }

    public Voto(Pauta pauta, SessaoVotacao sessao, String associadoId, String cpf, OpcaoVoto opcao, LocalDateTime votadoEm) {
        this.pauta = pauta;
        this.sessao = sessao;
        this.associadoId = associadoId;
        this.cpf = cpf;
        this.opcao = opcao;
        this.votadoEm = votadoEm;
    }

    public Long getId() {
        return id;
    }

    public Pauta getPauta() {
        return pauta;
    }

    public SessaoVotacao getSessao() {
        return sessao;
    }

    public String getAssociadoId() {
        return associadoId;
    }

    public String getCpf() {
        return cpf;
    }

    public OpcaoVoto getOpcao() {
        return opcao;
    }

    public LocalDateTime getVotadoEm() {
        return votadoEm;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setPauta(Pauta pauta) {
        this.pauta = pauta;
    }

    public void setSessao(SessaoVotacao sessao) {
        this.sessao = sessao;
    }

    public void setAssociadoId(String associadoId) {
        this.associadoId = associadoId;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public void setOpcao(OpcaoVoto opcao) {
        this.opcao = opcao;
    }

    public void setVotadoEm(LocalDateTime votadoEm) {
        this.votadoEm = votadoEm;
    }
}
