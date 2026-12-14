package mvc.http;

/** Associazione tra un metodo HTTP, un percorso e un gestore. */
public final class Route {

    private final HttpMethod method;
    private final PathPattern pattern;
    private final Handler handler;

    public Route(HttpMethod method, PathPattern pattern, Handler handler) {
        this.method = method;
        this.pattern = pattern;
        this.handler = handler;
    }

    public HttpMethod method() {
        return method;
    }

    public PathPattern pattern() {
        return pattern;
    }

    public Handler handler() {
        return handler;
    }

    boolean matchesMethod(HttpMethod requested) {
        return method == requested || (requested == HttpMethod.HEAD && method == HttpMethod.GET);
    }
}
