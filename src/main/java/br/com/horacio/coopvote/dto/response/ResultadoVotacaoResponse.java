package br.com.horacio.coopvote.dto.response;

import br.com.horacio.coopvote.domain.enums.ResultadoVotacao;
import br.com.horacio.coopvote.domain.enums.StatusSessao;

/**
 * Resposta agregada de resultado da votação.
 *
 * @author Horacio Barros
 */
public class ResultadoVotacaoResponse {

    private Long pautaId;
    private String titulo;
    private StatusSessao statusSessao;
    private long totalSim;
    private long totalNao;
    private long totalVotos;
    private ResultadoVotacao resultado;

    public ResultadoVotacaoResponse() {
    }

    public ResultadoVotacaoResponse(Long pautaId, String titulo, StatusSessao statusSessao, long totalSim, long totalNao, long totalVotos, ResultadoVotacao resultado) {
        this.pautaId = pautaId;
        this.titulo = titulo;
        this.statusSessao = statusSessao;
        this.totalSim = totalSim;
        this.totalNao = totalNao;
        this.totalVotos = totalVotos;
        this.resultado = resultado;
    }

    public Long getPautaId() {
        return pautaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public StatusSessao getStatusSessao() {
        return statusSessao;
    }

    public long getTotalSim() {
        return totalSim;
    }

    public long getTotalNao() {
        return totalNao;
    }

    public long getTotalVotos() {
        return totalVotos;
    }

    public ResultadoVotacao getResultado() {
        return resultado;
    }

    public void setPautaId(Long pautaId) {
        this.pautaId = pautaId;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setStatusSessao(StatusSessao statusSessao) {
        this.statusSessao = statusSessao;
    }

    public void setTotalSim(long totalSim) {
        this.totalSim = totalSim;
    }

    public void setTotalNao(long totalNao) {
        this.totalNao = totalNao;
    }

    public void setTotalVotos(long totalVotos) {
        this.totalVotos = totalVotos;
    }

    public void setResultado(ResultadoVotacao resultado) {
        this.resultado = resultado;
    }
}
