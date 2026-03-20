package br.com.horacio.coopvote.client;

import br.com.horacio.coopvote.client.dto.VotingPermissionResponse;

/**
 *
 * @author Horacio Barros
 */
public interface AssociadoVotingPermissionGateway {

    VotingPermissionResponse validate(String cpf);
}
