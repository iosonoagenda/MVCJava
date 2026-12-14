package mvc.core;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contenitore ordinato di attributi passati dal controller alla vista.
 *
 * <pre>{@code
 * model.add("title", "Elenco attività")
 *      .add("tasks", repository.findAll());
 * }</pre>
 */
public class Model {

    private final Map<String, Object> attributes = new LinkedHashMap<>();

    /** Aggiunge un attributo e restituisce il modello per concatenare le chiamate. */
    public Model add(String name, Object value) {
        attributes.put(name, value);
        return this;
    }

    /** Aggiunge tutti gli attributi di una mappa. */
    public Model addAll(Map<String, ?> values) {
        if (values != null) {
            values.forEach(attributes::put);
        }
        return this;
    }

    /** Restituisce l'attributo con il nome indicato, oppure {@code null}. */
    public Object get(String name) {
        return attributes.get(name);
    }

    /** Indica se l'attributo esiste (anche con valore {@code null}). */
    public boolean contains(String name) {
        return attributes.containsKey(name);
    }

    /** Vista non modificabile degli attributi. */
    public Map<String, Object> asMap() {
        return Collections.unmodifiableMap(attributes);
    }

    public int size() {
        return attributes.size();
    }

    public boolean isEmpty() {
        return attributes.isEmpty();
    }
}
