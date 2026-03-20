package br.com.horacio.coopvote.client;

/**
 * Utilitário para validação de CPF.
 *
 * Desenvolvido por Horacio Barros.
 *
 * @author Horacio Barros
 */
public final class CpfUtils {

    private CpfUtils() {
    }

    public static boolean isValid(String cpf) {
        if (cpf == null) {
            return false;
        }

        String digits = cpf.replaceAll("\\D", "");
        if (!digits.matches("\\d{11}")) {
            return false;
        }

        if (digits.chars().distinct().count() == 1) {
            return false;
        }

        int firstDigit = calculateVerifier(digits, 9, 10);
        int secondDigit = calculateVerifier(digits, 10, 11);

        return firstDigit == Character.getNumericValue(digits.charAt(9))
                && secondDigit == Character.getNumericValue(digits.charAt(10));
    }

    private static int calculateVerifier(String cpf, int length, int weightStart) {
        int sum = 0;
        int weight = weightStart;

        for (int i = 0; i < length; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * weight--;
        }

        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
