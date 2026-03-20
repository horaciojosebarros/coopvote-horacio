package br.com.horacio.coopvote.client;

import br.com.horacio.coopvote.client.dto.VotingPermissionResponse;
import br.com.horacio.coopvote.config.CpfValidationProperties;
import br.com.horacio.coopvote.domain.enums.VotingPermissionStatus;
import br.com.horacio.coopvote.exception.CpfNotValidException;
import br.com.horacio.coopvote.exception.UnableToVoteException;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Implementação fake do client de validação de CPF e permissão de voto.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
@Component
public class FakeAssociadoVotingPermissionGateway implements AssociadoVotingPermissionGateway {

    private final CpfValidationProperties cpfValidationProperties;

    public FakeAssociadoVotingPermissionGateway(CpfValidationProperties cpfValidationProperties) {
        this.cpfValidationProperties = cpfValidationProperties;
    }

    @Override
    public VotingPermissionResponse validate(String cpf) {
        if (!cpfValidationProperties.isEnabled()) {
            return new VotingPermissionResponse(VotingPermissionStatus.ABLE_TO_VOTE);
        }

        if (!CpfUtils.isValid(cpf)) {
            throw new CpfNotValidException("CPF inválido para operação de voto.");
        }

        boolean ableToVote = ThreadLocalRandom.current().nextBoolean();
        if (!ableToVote) {
            throw new UnableToVoteException("Associado não está apto a votar nesta simulação.");
        }

        return new VotingPermissionResponse(VotingPermissionStatus.ABLE_TO_VOTE);
    }
}
