package br.com.horacio.coopvote.dto.mobile;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ação executável pelo cliente mobile.
 *
 * @author Horacio Barros
 */
public class MobileActionResponse {

    private String label;
    private String metodo;
    private String url;
    private Map<String, Object> body = new LinkedHashMap<>();

    public MobileActionResponse() {
    }

    public MobileActionResponse(String label, String metodo, String url, Map<String, Object> body) {
        this.label = label;
        this.metodo = metodo;
        this.url = url;
        if (body != null) {
            this.body = body;
        }
    }

    public String getLabel() {
        return label;
    }

    public String getMetodo() {
        return metodo;
    }

    public String getUrl() {
        return url;
    }

    public Map<String, Object> getBody() {
        return body;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setMetodo(String metodo) {
        this.metodo = metodo;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setBody(Map<String, Object> body) {
        this.body = body;
    }
}
