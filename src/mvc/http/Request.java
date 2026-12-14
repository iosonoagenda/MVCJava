package mvc.http;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Richiesta HTTP in arrivo, con accesso a header, query string, form,
 * parametri di percorso, corpo, cookie e sessione.
 */
public final class Request {

    private final HttpMethod method;
    private final String path;
    private final Map<String, List<String>> headers;
    private final Map<String, List<String>> queryParams;
    private final Map<String, String> formParams;
    private final byte[] body;
    private final Map<String, String> cookies;
    private final SessionManager sessions;
    private final String sessionId;
    private final Map<String, String> pathParams = new LinkedHashMap<>();

    private Session session;
    private boolean newSession;

    /**
     * Costruttore usato dall'adapter HTTP di {@code MvcApplication}.
     * Le chiavi di {@code headers} devono essere in minuscolo.
     */
    public Request(HttpMethod method, String path,
                   Map<String, List<String>> headers,
                   Map<String, List<String>> queryParams,
                   Map<String, String> formParams,
                   byte[] body,
                   Map<String, String> cookies,
                   SessionManager sessions,
                   String sessionId) {
        this.method = method;
        this.path = path == null || path.isEmpty() ? "/" : path;
        this.headers = headers == null ? Map.of() : headers;
        this.queryParams = queryParams == null ? Map.of() : queryParams;
        this.formParams = formParams == null ? Map.of() : formParams;
        this.body = body == null ? new byte[0] : body;
        this.cookies = cookies == null ? Map.of() : cookies;
        this.sessions = sessions;
        this.sessionId = sessionId;
    }

    public HttpMethod method() {
        return method;
    }

    public String path() {
        return path;
    }

    /** Primo valore di un header (case-insensitive), oppure {@code null}. */
    public String header(String name) {
        List<String> values = headers.get(name.toLowerCase(Locale.ROOT));
        return values == null || values.isEmpty() ? null : values.get(0);
    }

    public List<String> headers(String name) {
        return headers.getOrDefault(name.toLowerCase(Locale.ROOT), List.of());
    }

    public String contentType() {
        return header("Content-Type");
    }

    public String query(String name) {
        List<String> values = queryParams.get(name);
        return values == null || values.isEmpty() ? null : values.get(0);
    }

    public String query(String name, String defaultValue) {
        String value = query(name);
        return value == null ? defaultValue : value;
    }

    public List<String> queryAll(String name) {
        return queryParams.getOrDefault(name, List.of());
    }

    public Map<String, List<String>> queryParams() {
        return Collections.unmodifiableMap(queryParams);
    }

    public String form(String name) {
        return formParams.get(name);
    }

    public String form(String name, String defaultValue) {
        String value = form(name);
        return value == null ? defaultValue : value;
    }

    public Map<String, String> form() {
        return Collections.unmodifiableMap(formParams);
    }

    /** Cerca un parametro prima nel percorso, poi nella query, poi nel form. */
    public String param(String name) {
        if (pathParams.containsKey(name)) {
            return pathParams.get(name);
        }
        String query = query(name);
        return query != null ? query : form(name);
    }

    public String pathParam(String name) {
        return pathParams.get(name);
    }

    public Map<String, String> pathParams() {
        return Collections.unmodifiableMap(pathParams);
    }

    /** Chiamato dal dispatcher dopo il matching della rotta. */
    public void setPathParams(Map<String, String> params) {
        pathParams.clear();
        if (params != null) {
            pathParams.putAll(params);
        }
    }

    /** Corpo della richiesta come testo UTF-8. */
    public String body() {
        return new String(body, StandardCharsets.UTF_8);
    }

    /** Copia dei byte del corpo della richiesta. */
    public byte[] bodyBytes() {
        return body.clone();
    }

    public String cookie(String name) {
        return cookies.get(name);
    }

    public Map<String, String> cookies() {
        return Collections.unmodifiableMap(cookies);
    }

    /** Sessione corrente, creata se non esiste ancora. */
    public Session session() {
        if (session == null) {
            if (sessionId != null && sessions != null) {
                session = sessions.find(sessionId);
            }
            if (session == null) {
                if (sessions == null) {
                    throw new IllegalStateException("Gestione delle sessioni non configurata");
                }
                session = sessions.create();
                newSession = true;
            }
        }
        return session;
    }

    /** Sessione corrente senza crearla, oppure {@code null}. */
    public Session sessionOrNull() {
        if (session == null && sessionId != null && sessions != null) {
            session = sessions.find(sessionId);
        }
        return session;
    }

    public boolean hasSession() {
        return sessionOrNull() != null;
    }

    /** Indica se la sessione è stata creata durante questa richiesta. */
    public boolean isNewSession() {
        return newSession;
    }

    /** Salva un messaggio flash per la prossima richiesta. */
    public void flash(String key, Object value) {
        session().flash(key, value);
    }

    /** Restituisce e svuota i messaggi flash della sessione. */
    public Map<String, Object> consumeFlash() {
        Session current = sessionOrNull();
        return current == null ? Map.of() : current.consumeFlash();
    }
}
