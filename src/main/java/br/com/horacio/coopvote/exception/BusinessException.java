package br.com.horacio.coopvote.exception;

/**
 * Exceção base de negócio.
 *
 * @author Horacio Barros
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
