package br.com.horacio.coopvote.exception;

/**
 *
 * @author Horacio Barros
 */
public class ClosedSessionException extends BusinessException {

    public ClosedSessionException(String message) {
        super(message);
    }
}
