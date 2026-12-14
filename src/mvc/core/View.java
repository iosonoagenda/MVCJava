package mvc.core;

import mvc.http.Request;
import mvc.http.Response;

/**
 * Una vista sa come trasformare un {@link Model} nella risposta HTTP.
 * Implementa questa interfaccia per creare viste personalizzate
 * (CSV, XML, PDF, ...).
 */
public interface View {

    /**
     * Scrive il contenuto della vista nella risposta.
     *
     * @param request  richiesta corrente (utile per cookie, sessioni, ...)
     * @param response risposta da popolare
     * @param model    dati preparati dal controller
     * @throws Exception se la vista non può essere generata
     */
    void render(Request request, Response response, Model model) throws Exception;
}
