package br.com.horacio.coopvote.exception;

/**
 *
 * @author Horacio Barros
 */
public class DuplicateVoteException extends BusinessException {

    public DuplicateVoteException(String message) {
        super(message);
    }
}
