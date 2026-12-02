package hiragi.innovatracker.util;

import java.util.Locale;

/** Normalização de textos vindos da API, usada pelos mappers e pelos services. */
public final class Texto {

    private Texto() {
    }

    public static String limpar(String valor) {
        return valor == null ? "" : valor.trim();
    }

    /** Texto opcional: vazio vira null. */
    public static String limparOuNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public static String maiusculas(String valor) {
        return limpar(valor).toUpperCase(Locale.ROOT);
    }

    public static String email(String valor) {
        return limpar(valor).toLowerCase(Locale.ROOT);
    }

    public static boolean preenchido(String valor) {
        return valor != null && !valor.isBlank();
    }

    /** Padrão para LIKE "contém", em minúsculas (use com cb.lower(campo)). */
    public static String contem(String valor) {
        return "%" + limpar(valor).toLowerCase(Locale.ROOT) + "%";
    }
}
