package mvc;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import mvc.annotations.DeleteMapping;
import mvc.annotations.GetMapping;
import mvc.annotations.PatchMapping;
import mvc.annotations.PostMapping;
import mvc.annotations.PutMapping;
import mvc.http.ControllerMethod;
import mvc.http.Dispatcher;
import mvc.http.Handler;
import mvc.http.HttpMethod;
import mvc.http.Request;
import mvc.http.Response;
import mvc.http.Router;
import mvc.http.SessionManager;
import mvc.http.StaticFiles;
import mvc.view.TemplateViewResolver;
import mvc.view.ViewResolver;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Applicazione MVC: configurazione, registrazione delle rotte e server HTTP.
 *
 * <pre>{@code
 * MvcApplication.create(8080)
 *     .views(Path.of("views"))
 *     .staticFiles(Path.of("public"))
 *     .controllers(new HomeController())
 *     .start();
 * }</pre>
 */
public final class MvcApplication {

    private int port = 8080;
    private boolean debug = true;
    private final Router router = new Router();
    private final List<Object> controllers = new ArrayList<>();
    private final SessionManager sessions = new SessionManager();
    private ViewResolver viewResolver;
    private StaticFiles staticFiles;
    private HttpServer server;
    private ExecutorService executor;

    private MvcApplication() {
    }

    public static MvcApplication create() {
        return new MvcApplication();
    }

    public static MvcApplication create(int port) {
        return new MvcApplication().port(port);
    }

    /** Porta configurata, oppure quella reale una volta avviato il server. */
    public int port() {
        return server == null ? port : server.getAddress().getPort();
    }

    public MvcApplication port(int port) {
        if (server != null) {
            throw new IllegalStateException("Il server è già avviato");
        }
        this.port = port;
        return this;
    }

    /** Abilita o disabilita lo stack trace nelle pagine di errore 500. */
    public MvcApplication debug(boolean debug) {
        this.debug = debug;
        return this;
    }

    /** Usa i template dentro {@code directory} (convenzione: {@code views}). */
    public MvcApplication views(Path directory) {
        this.viewResolver = new TemplateViewResolver(directory);
        return this;
    }

    /** Usa un resolver di viste personalizzato. */
    public MvcApplication views(ViewResolver resolver) {
        this.viewResolver = resolver;
        return this;
    }

    /** Serve i file statici da {@code directory} (convenzione: {@code public}). */
    public MvcApplication staticFiles(Path directory) {
        this.staticFiles = new StaticFiles(directory);
        return this;
    }

    /** Registra gli oggetti controller: le annotazioni vengono lette all'avvio. */
    public MvcApplication controllers(Object... controllers) {
        if (server != null) {
            throw new IllegalStateException("Registra i controller prima di avviare il server");
        }
        Collections.addAll(this.controllers, controllers);
        return this;
    }

    public MvcApplication route(HttpMethod method, String pattern, Handler handler) {
        router.route(method, pattern, handler);
        return this;
    }

    public MvcApplication get(String pattern, Handler handler) {
        router.get(pattern, handler);
        return this;
    }

    public MvcApplication post(String pattern, Handler handler) {
        router.post(pattern, handler);
        return this;
    }

    public MvcApplication put(String pattern, Handler handler) {
        router.put(pattern, handler);
        return this;
    }

    public MvcApplication patch(String pattern, Handler handler) {
        router.patch(pattern, handler);
        return this;
    }

    public MvcApplication delete(String pattern, Handler handler) {
        router.delete(pattern, handler);
        return this;
    }

    /** Avvia il server HTTP. Chiamare {@link #stop()} per fermarlo. */
    public MvcApplication start() throws IOException {
        if (server != null) {
            return this;
        }
        ViewResolver resolver = viewResolver != null
                ? viewResolver
                : new TemplateViewResolver(Path.of("views"));
        for (Object controller : controllers) {
            registerController(controller, resolver);
        }
        StaticFiles files = staticFiles != null ? staticFiles : new StaticFiles(Path.of("public"));
        Dispatcher dispatcher = new Dispatcher(router, resolver, files, debug);

        server = HttpServer.create(new InetSocketAddress(port), 0);
        executor = Executors.newCachedThreadPool();
        server.setExecutor(executor);
        server.createContext("/", exchange -> handle(exchange, dispatcher));
        server.start();
        System.out.println("MVC avviato su http://localhost:" + port());
        return this;
    }

    /** Ferma il server e il pool di thread. */
    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    private void registerController(Object controller, ViewResolver resolver) {
        Objects.requireNonNull(controller, "controller");
        for (Method method : controller.getClass().getMethods()) {
            Mapping mapping = findMapping(method);
            if (mapping != null) {
                router.route(mapping.method(), mapping.path(), new ControllerMethod(controller, method, resolver));
            }
        }
    }

    private static Mapping findMapping(Method method) {
        GetMapping get = method.getAnnotation(GetMapping.class);
        if (get != null) {
            return new Mapping(HttpMethod.GET, get.value());
        }
        PostMapping post = method.getAnnotation(PostMapping.class);
        if (post != null) {
            return new Mapping(HttpMethod.POST, post.value());
        }
        PutMapping put = method.getAnnotation(PutMapping.class);
        if (put != null) {
            return new Mapping(HttpMethod.PUT, put.value());
        }
        PatchMapping patch = method.getAnnotation(PatchMapping.class);
        if (patch != null) {
            return new Mapping(HttpMethod.PATCH, patch.value());
        }
        DeleteMapping delete = method.getAnnotation(DeleteMapping.class);
        if (delete != null) {
            return new Mapping(HttpMethod.DELETE, delete.value());
        }
        return null;
    }

    private record Mapping(HttpMethod method, String path) {
    }

    // --------------------------------------------------------------- adapter

    private void handle(HttpExchange exchange, Dispatcher dispatcher) throws IOException {
        try {
            HttpMethod method = HttpMethod.parse(exchange.getRequestMethod());
            if (method == null) {
                exchange.sendResponseHeaders(400, -1);
                return;
            }
            Request request;
            try {
                request = buildRequest(exchange, method);
            } catch (IllegalArgumentException e) {
                exchange.sendResponseHeaders(400, -1);
                return;
            }
            Response response = new Response();
            try {
                dispatcher.handle(request, response);
            } catch (Exception e) {
                response.status(500).text("Errore interno del server: " + e);
                if (debug) {
                    e.printStackTrace();
                }
            }
            if (request.isNewSession()) {
                response.cookie(SessionManager.COOKIE_NAME, request.session().id());
            }
            writeResponse(exchange, method, response);
        } finally {
            exchange.close();
        }
    }

    private Request buildRequest(HttpExchange exchange, HttpMethod method) throws IOException {
        Map<String, List<String>> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        exchange.getRequestHeaders().forEach((name, values) ->
                headers.put(name.toLowerCase(Locale.ROOT), new ArrayList<>(values)));

        Map<String, List<String>> query = parseParameters(exchange.getRequestURI().getRawQuery());
        byte[] body = exchange.getRequestBody().readAllBytes();

        Map<String, String> form = new LinkedHashMap<>();
        String contentType = headers.getOrDefault("content-type", List.of()).stream()
                .findFirst().orElse("");
        if (contentType.toLowerCase(Locale.ROOT).startsWith("application/x-www-form-urlencoded")
                && body.length > 0) {
            parseParameters(new String(body, StandardCharsets.UTF_8)).forEach((name, values) -> {
                if (!values.isEmpty()) {
                    form.put(name, values.get(0));
                }
            });
        }

        Map<String, String> cookies = parseCookies(headers.getOrDefault("cookie", List.of()));
        String sessionId = cookies.get(SessionManager.COOKIE_NAME);
        String path = exchange.getRequestURI().getPath();
        if (path == null || path.isEmpty()) {
            path = "/";
        }
        return new Request(method, path, headers, query, form, body, cookies, sessions, sessionId);
    }

    private static Map<String, List<String>> parseParameters(String raw) {
        Map<String, List<String>> result = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        for (String pair : raw.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int equals = pair.indexOf('=');
            String name = equals < 0 ? pair : pair.substring(0, equals);
            String value = equals < 0 ? "" : pair.substring(equals + 1);
            name = URLDecoder.decode(name, StandardCharsets.UTF_8);
            value = URLDecoder.decode(value, StandardCharsets.UTF_8);
            result.computeIfAbsent(name, key -> new ArrayList<>()).add(value);
        }
        return result;
    }

    private static Map<String, String> parseCookies(List<String> cookieHeaders) {
        Map<String, String> cookies = new LinkedHashMap<>();
        for (String header : cookieHeaders) {
            for (String part : header.split(";")) {
                String pair = part.trim();
                if (pair.isEmpty()) {
                    continue;
                }
                int equals = pair.indexOf('=');
                if (equals <= 0) {
                    continue;
                }
                String name = pair.substring(0, equals).trim();
                String value = pair.substring(equals + 1).trim();
                try {
                    value = URLDecoder.decode(value, StandardCharsets.UTF_8);
                } catch (IllegalArgumentException ignored) {
                    // cookie non codificato: si usa il valore grezzo
                }
                cookies.putIfAbsent(name, value);
            }
        }
        return cookies;
    }

    private static void writeResponse(HttpExchange exchange, HttpMethod method, Response response) throws IOException {
        for (Map.Entry<String, List<String>> header : response.headers().entrySet()) {
            for (String value : header.getValue()) {
                exchange.getResponseHeaders().add(header.getKey(), value);
            }
        }
        byte[] body = response.bodyBytes();
        if (body.length > 0 && response.header("Content-Type") == null) {
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        }
        int status = response.status();
        boolean bodyAllowed = method != HttpMethod.HEAD && status != 204 && status != 304;
        if (!bodyAllowed) {
            exchange.sendResponseHeaders(status, -1);
            return;
        }
        exchange.sendResponseHeaders(status, body.length == 0 ? -1 : body.length);
        if (body.length > 0) {
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        }
    }
}
