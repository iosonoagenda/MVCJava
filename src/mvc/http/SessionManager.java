package mvc.http;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gestore delle sessioni in memoria con scadenza configurabile.
 * Il cookie usato è {@value #COOKIE_NAME}.
 */
public final class SessionManager {

    public static final String COOKIE_NAME = "MVC_SESSION";
    static final String FLASH_KEY = "__flash";

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final long timeoutMillis;

    public SessionManager() {
        this(Duration.ofMinutes(30));
    }

    public SessionManager(Duration timeout) {
        this.timeoutMillis = timeout.toMillis();
    }

    public Session create() {
        cleanup();
        Session session = new Session(UUID.randomUUID().toString().replace("-", ""));
        sessions.put(session.id(), session);
        return session;
    }

    /** Trova una sessione valida, aggiornandone l'ultimo accesso. */
    public Session find(String id) {
        if (id == null) {
            return null;
        }
        Session session = sessions.get(id);
        if (session == null) {
            return null;
        }
        if (System.currentTimeMillis() - session.lastAccess() > timeoutMillis) {
            sessions.remove(id);
            return null;
        }
        session.touch();
        return session;
    }

    public void destroy(String id) {
        if (id != null) {
            sessions.remove(id);
        }
    }

    public int size() {
        return sessions.size();
    }

    private void cleanup() {
        if (sessions.size() < 100) {
            return;
        }
        long now = System.currentTimeMillis();
        sessions.forEach((id, session) -> {
            if (now - session.lastAccess() > timeoutMillis) {
                sessions.remove(id, session);
            }
        });
    }
}
