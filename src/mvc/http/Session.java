package mvc.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sessione utente in memoria, identificata dal cookie {@code MVC_SESSION}.
 * Gli attributi sono thread-safe: più richieste dello stesso utente
 * possono accedervi contemporaneamente.
 */
public final class Session {

    private final String id;
    private final long createdAt = System.currentTimeMillis();
    private volatile long lastAccess = createdAt;
    private final Map<String, Object> attributes = new ConcurrentHashMap<>();
    private final Object flashLock = new Object();

    Session(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public long createdAt() {
        return createdAt;
    }

    public long lastAccess() {
        return lastAccess;
    }

    void touch() {
        lastAccess = System.currentTimeMillis();
    }

    public Object get(String name) {
        return attributes.get(name);
    }

    public String getString(String name) {
        Object value = get(name);
        return value == null ? null : value.toString();
    }

    public boolean has(String name) {
        return attributes.containsKey(name);
    }

    public Session set(String name, Object value) {
        if (value == null) {
            attributes.remove(name);
        } else {
            attributes.put(name, value);
        }
        return this;
    }

    public Object remove(String name) {
        return attributes.remove(name);
    }

    public Map<String, Object> attributes() {
        return Collections.unmodifiableMap(attributes);
    }

    /** Salva un messaggio "flash": sopravvive solo alla prossima richiesta. */
    @SuppressWarnings("unchecked")
    public void flash(String key, Object value) {
        synchronized (flashLock) {
            Object existing = attributes.get(SessionManager.FLASH_KEY);
            Map<String, Object> flash;
            if (existing instanceof Map<?, ?> map) {
                flash = (Map<String, Object>) map;
            } else {
                flash = new LinkedHashMap<>();
                attributes.put(SessionManager.FLASH_KEY, flash);
            }
            flash.put(key, value);
        }
    }

    /** Restituisce e rimuove i messaggi flash accumulati. */
    @SuppressWarnings("unchecked")
    public Map<String, Object> consumeFlash() {
        synchronized (flashLock) {
            Object existing = attributes.remove(SessionManager.FLASH_KEY);
            if (!(existing instanceof Map<?, ?> map)) {
                return Map.of();
            }
            return Collections.unmodifiableMap(new LinkedHashMap<>((Map<String, Object>) map));
        }
    }
}
