package br.com.horacio.coopvote.exception;

/**
 * Exceção para recurso não encontrado.
 *
 * @author Horacio Barros
 */
public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        super(message);
    }
}
