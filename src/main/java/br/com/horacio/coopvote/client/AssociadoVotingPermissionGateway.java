package br.com.horacio.coopvote.client;

import br.com.horacio.coopvote.client.dto.VotingPermissionResponse;

/**
 * Fachada de validação e permissão de voto do associado.
 *
 * @author Horacio Barros
 */
public interface AssociadoVotingPermissionGateway {

    VotingPermissionResponse validate(String cpf);
}
