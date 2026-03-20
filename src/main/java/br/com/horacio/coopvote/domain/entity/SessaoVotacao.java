package br.com.horacio.coopvote.domain.entity;

import br.com.horacio.coopvote.domain.enums.StatusSessao;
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

import java.time.LocalDateTime;

/**
 * Entidade de sessão de votação.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Entity
@Table(name = "sessao_votacao")
public class SessaoVotacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pauta_id", nullable = false)
    private Pauta pauta;

    @Column(name = "aberta_em", nullable = false)
    private LocalDateTime abertaEm;

    @Column(name = "fecha_em", nullable = false)
    private LocalDateTime fechaEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSessao status;

    public SessaoVotacao() {
    }

    public SessaoVotacao(Pauta pauta, LocalDateTime abertaEm, LocalDateTime fechaEm, StatusSessao status) {
        this.pauta = pauta;
        this.abertaEm = abertaEm;
        this.fechaEm = fechaEm;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Pauta getPauta() {
        return pauta;
    }

    public LocalDateTime getAbertaEm() {
        return abertaEm;
    }

    public LocalDateTime getFechaEm() {
        return fechaEm;
    }

    public StatusSessao getStatus() {
        return status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setPauta(Pauta pauta) {
        this.pauta = pauta;
    }

    public void setAbertaEm(LocalDateTime abertaEm) {
        this.abertaEm = abertaEm;
    }

    public void setFechaEm(LocalDateTime fechaEm) {
        this.fechaEm = fechaEm;
    }

    public void setStatus(StatusSessao status) {
        this.status = status;
    }
}
