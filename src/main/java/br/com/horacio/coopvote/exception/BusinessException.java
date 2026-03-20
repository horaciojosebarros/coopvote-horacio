package br.com.horacio.coopvote.exception;

/**
 *
 * @author Horacio Barros
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
