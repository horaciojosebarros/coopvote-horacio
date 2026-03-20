package br.com.horacio.coopvote.dto.request;

import br.com.horacio.coopvote.domain.enums.OpcaoVoto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Requisição para registro de voto.
 *
 * @author Horacio Barros
 */
public class RegistrarVotoRequest {

    @NotBlank(message = "O identificador do associado é obrigatório.")
    private String associadoId;

    @NotBlank(message = "O CPF é obrigatório.")
    @Pattern(regexp = "\\d{11}", message = "O CPF deve conter 11 dígitos numéricos.")
    private String cpf;

    @NotNull(message = "O voto é obrigatório.")
    private OpcaoVoto voto;

    public RegistrarVotoRequest() {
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

    public void setAssociadoId(String associadoId) {
        this.associadoId = associadoId;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public void setVoto(OpcaoVoto voto) {
        this.voto = voto;
    }
}
