package br.com.horacio.coopvote.exception;

/**
 * Exceção para associado sem permissão de voto.
 *
 * @author Horacio Barros
 */
public class UnableToVoteException extends BusinessException {

    public UnableToVoteException(String message) {
        super(message);
    }
}
