package br.com.horacio.coopvote.dto.mobile;

/**
 * Opção de seleção para o cliente mobile.
 *
 * @author Horacio Barros
 */
public class MobileSelectionOptionResponse {

    private String label;
    private MobileActionResponse acao;

    public MobileSelectionOptionResponse() {
    }

    public MobileSelectionOptionResponse(String label, MobileActionResponse acao) {
        this.label = label;
        this.acao = acao;
    }

    public String getLabel() {
        return label;
    }

    public MobileActionResponse getAcao() {
        return acao;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setAcao(MobileActionResponse acao) {
        this.acao = acao;
    }
}
