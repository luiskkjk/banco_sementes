package hiragi.innovatracker.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CpfValidator implements ConstraintValidator<Cpf, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        // campo vazio fica por conta do @NotBlank
        return valor == null || valor.isBlank() || isValido(valor);
    }

    /** Remove pontos, traço e espaços. */
    public static String somenteDigitos(String cpf) {
        return cpf == null ? "" : cpf.replaceAll("[.\\-\\s]", "");
    }

    public static boolean isValido(String cpf) {
        String d = somenteDigitos(cpf);
        if (!d.matches("\\d{11}") || d.chars().distinct().count() == 1) {
            return false; // tamanho errado, letras ou sequência repetida (111.111.111-11)
        }
        return digito(d, 9) == d.charAt(9) - '0' && digito(d, 10) == d.charAt(10) - '0';
    }

    /** Dígito verificador calculado sobre os primeiros {@code tamanho} dígitos (módulo 11). */
    private static int digito(String d, int tamanho) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) {
            soma += (d.charAt(i) - '0') * (tamanho + 1 - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}
