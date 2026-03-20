package br.com.horacio.coopvote.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Propriedades da validação fake de CPF.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Component
@ConfigurationProperties(prefix = "coopvote.cpf-validation")
public class CpfValidationProperties {

    private boolean enabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
