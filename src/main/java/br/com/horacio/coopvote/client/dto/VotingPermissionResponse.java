package br.com.horacio.coopvote.client.dto;

import br.com.horacio.coopvote.domain.enums.VotingPermissionStatus;

/**
 * Resposta do gateway fake de permissão de voto.
 *
 * @author Horacio Barros
 */
public class VotingPermissionResponse {

    private VotingPermissionStatus status;

    public VotingPermissionResponse() {
    }

    public VotingPermissionResponse(VotingPermissionStatus status) {
        this.status = status;
    }

    public VotingPermissionStatus getStatus() {
        return status;
    }

    public void setStatus(VotingPermissionStatus status) {
        this.status = status;
    }
}
