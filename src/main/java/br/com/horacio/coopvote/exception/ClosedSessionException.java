package br.com.horacio.coopvote.exception;

/**
 * Exceção para sessão encerrada ou conflito de sessão aberta.
 *
 * @author Horacio Barros
 */
public class ClosedSessionException extends BusinessException {

    public ClosedSessionException(String message) {
        super(message);
    }
}
