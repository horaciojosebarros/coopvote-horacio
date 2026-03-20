package br.com.horacio.coopvote.exception;

/**
 * Exceção para voto duplicado.
 *
 * @author Horacio Barros
 */
public class DuplicateVoteException extends BusinessException {

    public DuplicateVoteException(String message) {
        super(message);
    }
}
