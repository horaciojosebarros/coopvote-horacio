package br.com.horacio.coopvote.dto.mobile;

import br.com.horacio.coopvote.domain.enums.TipoTela;

import java.util.ArrayList;
import java.util.List;

/**
 * Estrutura de tela para o aplicativo mobile.
 *
 * @author Horacio Barros
 */
public class MobileScreenResponse {

    private TipoTela tipo;
    private String titulo;
    private String descricao;
    private List<MobileFieldResponse> itens = new ArrayList<>();
    private List<MobileActionResponse> acoes = new ArrayList<>();
    private List<MobileSelectionOptionResponse> opcoes = new ArrayList<>();

    public MobileScreenResponse() {
    }

    public MobileScreenResponse(TipoTela tipo, String titulo, String descricao) {
        this.tipo = tipo;
        this.titulo = titulo;
        this.descricao = descricao;
    }

    public TipoTela getTipo() {
        return tipo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public List<MobileFieldResponse> getItens() {
        return itens;
    }

    public List<MobileActionResponse> getAcoes() {
        return acoes;
    }

    public List<MobileSelectionOptionResponse> getOpcoes() {
        return opcoes;
    }

    public void setTipo(TipoTela tipo) {
        this.tipo = tipo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setItens(List<MobileFieldResponse> itens) {
        this.itens = itens;
    }

    public void setAcoes(List<MobileActionResponse> acoes) {
        this.acoes = acoes;
    }

    public void setOpcoes(List<MobileSelectionOptionResponse> opcoes) {
        this.opcoes = opcoes;
    }
}
