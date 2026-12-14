package mvc.http;

/**
 * Gestore di una richiesta HTTP: è ciò che una rotta esegue.
 * Può essere un metodo di un controller oppure una lambda registrata
 * direttamente con {@code MvcApplication.get("/percorso", handler)}.
 */
@FunctionalInterface
public interface Handler {

    void handle(Request request, Response response) throws Exception;
}
