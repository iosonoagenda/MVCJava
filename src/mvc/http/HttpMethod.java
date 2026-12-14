package mvc.http;

import java.util.Locale;

/** Metodi HTTP supportati dal framework. */
public enum HttpMethod {
    GET, POST, PUT, PATCH, DELETE, HEAD, OPTIONS;

    /** Converte il nome di un metodo HTTP, restituendo {@code null} se sconosciuto. */
    public static HttpMethod parse(String method) {
        if (method == null || method.isBlank()) {
            return null;
        }
        try {
            return valueOf(method.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
