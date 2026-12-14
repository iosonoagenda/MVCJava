package mvc.http;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Risposta HTTP costruita dal controller o dalla vista.
 * Il contenuto resta in memoria finché il server non la invia al client.
 */
public final class Response {

    private int status = 200;
    private final Map<String, List<String>> headers = new LinkedHashMap<>();
    private byte[] body = new byte[0];

    public int status() {
        return status;
    }

    public Response status(int status) {
        this.status = status;
        return this;
    }

    /** Aggiunge un header (può essere chiamato più volte per lo stesso nome). */
    public Response header(String name, String value) {
        headers.computeIfAbsent(name, key -> new ArrayList<>()).add(value);
        return this;
    }

    /** Imposta (sostituendo) il Content-Type. */
    public Response contentType(String value) {
        headers.put("Content-Type", new ArrayList<>(List.of(value)));
        return this;
    }

    public String header(String name) {
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name) && !entry.getValue().isEmpty()) {
                return entry.getValue().get(0);
            }
        }
        return null;
    }

    public Map<String, List<String>> headers() {
        return Collections.unmodifiableMap(headers);
    }

    public Response body(byte[] bytes) {
        this.body = bytes == null ? new byte[0] : bytes.clone();
        return this;
    }

    /** Scrive testo UTF-8 senza cambiare il Content-Type. */
    public Response send(String text) {
        return body(text == null ? new byte[0] : text.getBytes(StandardCharsets.UTF_8));
    }

    public Response html(String html) {
        return contentType("text/html; charset=utf-8").send(html);
    }

    public Response text(String text) {
        return contentType("text/plain; charset=utf-8").send(text);
    }

    public Response json(String json) {
        return contentType("application/json; charset=utf-8").send(json);
    }

    /** Reindirizzamento 302 verso {@code location}. */
    public Response redirect(String location) {
        status(302);
        header("Location", location);
        return this;
    }

    /** Imposta un cookie di sessione (senza scadenza esplicita). */
    public Response cookie(String name, String value) {
        return cookie(name, value, -1);
    }

    /** Imposta un cookie; {@code maxAgeSeconds} negativo = cookie di sessione. */
    public Response cookie(String name, String value, int maxAgeSeconds) {
        StringBuilder cookie = new StringBuilder();
        cookie.append(name).append('=').append(URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8));
        cookie.append("; Path=/; HttpOnly; SameSite=Lax");
        if (maxAgeSeconds >= 0) {
            cookie.append("; Max-Age=").append(maxAgeSeconds);
        }
        return header("Set-Cookie", cookie.toString());
    }

    public byte[] bodyBytes() {
        return body.clone();
    }

    public String bodyText() {
        return new String(body, StandardCharsets.UTF_8);
    }

    public int bodyLength() {
        return body.length;
    }

    public boolean hasBody() {
        return body.length > 0;
    }
}
