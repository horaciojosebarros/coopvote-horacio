package br.com.horacio.coopvote.dto.mobile;

import br.com.horacio.coopvote.domain.enums.TipoCampo;

/**
 * Campo de formulário para o cliente mobile.
 *
 * @author Horacio Barros
 */
public class MobileFieldResponse {

    private String id;
    private TipoCampo tipoCampo;
    private String label;
    private boolean obrigatorio;

    public MobileFieldResponse() {
    }

    public MobileFieldResponse(String id, TipoCampo tipoCampo, String label, boolean obrigatorio) {
        this.id = id;
        this.tipoCampo = tipoCampo;
        this.label = label;
        this.obrigatorio = obrigatorio;
    }

    public String getId() {
        return id;
    }

    public TipoCampo getTipoCampo() {
        return tipoCampo;
    }

    public String getLabel() {
        return label;
    }

    public boolean isObrigatorio() {
        return obrigatorio;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setTipoCampo(TipoCampo tipoCampo) {
        this.tipoCampo = tipoCampo;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setObrigatorio(boolean obrigatorio) {
        this.obrigatorio = obrigatorio;
    }
}
