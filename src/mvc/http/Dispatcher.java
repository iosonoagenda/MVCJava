package mvc.http;

import mvc.core.Model;
import mvc.core.View;
import mvc.view.ViewResolver;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Smista una richiesta: matching della rotta, invocazione del gestore,
 * file statici e pagine di errore.
 */
public final class Dispatcher {

    private final Router router;
    private final ViewResolver viewResolver;
    private final StaticFiles staticFiles;
    private final boolean debug;

    public Dispatcher(Router router, ViewResolver viewResolver, StaticFiles staticFiles, boolean debug) {
        this.router = router;
        this.viewResolver = viewResolver;
        this.staticFiles = staticFiles;
        this.debug = debug;
    }

    public void handle(Request request, Response response) {
        Router.MatchResult match = router.match(request.method(), request.path());
        if (match.found()) {
            request.setPathParams(match.pathParams());
            try {
                match.route().handler().handle(request, response);
            } catch (Exception e) {
                renderError(request, response, 500, "Errore interno del server", e);
            }
            return;
        }
        if (match.methodNotAllowed()) {
            response.header("Allow", match.allowHeader());
            if (request.method() == HttpMethod.OPTIONS) {
                response.status(204);
                return;
            }
            renderError(request, response, 405,
                    "Metodo " + request.method() + " non consentito per " + request.path(), null);
            return;
        }
        try {
            if (staticFiles != null && staticFiles.handle(request, response)) {
                return;
            }
        } catch (IOException e) {
            renderError(request, response, 500, "Errore nella lettura dei file statici", e);
            return;
        }
        renderError(request, response, 404, "Pagina non trovata: " + request.path(), null);
    }

    /** Costruisce una risposta di errore, usando i template se disponibili. */
    public void renderError(Request request, Response response, int status, String message, Throwable error) {
        response.status(status);
        Model model = new Model();
        model.add("title", status + " · Errore");
        model.add("status", status);
        model.add("message", message);
        model.add("path", request.path());
        if (error != null) {
            model.add("error", error);
            if (debug) {
                model.add("stackTrace", stackTrace(error));
            }
        }

        View view = null;
        if (viewResolver != null) {
            view = viewResolver.resolve("errors/" + status);
            if (view == null) {
                view = viewResolver.resolve("error");
            }
        }
        if (view != null) {
            try {
                view.render(request, response, model);
                return;
            } catch (Exception ignored) {
                // si passa al fallback testuale
            }
        }

        response.contentType("text/plain; charset=utf-8");
        StringBuilder text = new StringBuilder(status).append(' ').append(message);
        if (error != null && debug) {
            text.append("\n\n").append(stackTrace(error));
        }
        response.send(text.toString());
    }

    private static String stackTrace(Throwable error) {
        StringWriter writer = new StringWriter();
        error.printStackTrace(new PrintWriter(writer));
        return writer.toString();
    }
}
