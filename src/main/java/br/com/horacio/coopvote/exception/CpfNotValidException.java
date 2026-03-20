package br.com.horacio.coopvote.exception;

/**
 * Exceção para CPF inválido.
 *
 * @author Horacio Barros
 */
public class CpfNotValidException extends BusinessException {

    public CpfNotValidException(String message) {
        super(message);
    }
}
