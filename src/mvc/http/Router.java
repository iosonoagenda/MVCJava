package mvc.http;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Registro delle rotte dell'applicazione. Il matching preferisce la rotta
 * con più segmenti fissi (più specifica) e distingue tra "non trovata" e
 * "metodo non consentito".
 */
public final class Router {

    private final List<Route> routes = new CopyOnWriteArrayList<>();

    public Router get(String pattern, Handler handler) {
        return route(HttpMethod.GET, pattern, handler);
    }

    public Router post(String pattern, Handler handler) {
        return route(HttpMethod.POST, pattern, handler);
    }

    public Router put(String pattern, Handler handler) {
        return route(HttpMethod.PUT, pattern, handler);
    }

    public Router patch(String pattern, Handler handler) {
        return route(HttpMethod.PATCH, pattern, handler);
    }

    public Router delete(String pattern, Handler handler) {
        return route(HttpMethod.DELETE, pattern, handler);
    }

    public Router route(HttpMethod method, String pattern, Handler handler) {
        if (method == null) {
            throw new IllegalArgumentException("Il metodo HTTP è obbligatorio");
        }
        if (handler == null) {
            throw new IllegalArgumentException("Il gestore della rotta è obbligatorio");
        }
        routes.add(new Route(method, PathPattern.of(pattern), handler));
        return this;
    }

    public List<Route> routes() {
        return List.copyOf(routes);
    }

    /** Cerca la migliore rotta per metodo e percorso. */
    public MatchResult match(HttpMethod method, String path) {
        Route best = null;
        Map<String, String> bestParams = null;
        Set<HttpMethod> allowed = EnumSet.noneOf(HttpMethod.class);

        for (Route route : routes) {
            Map<String, String> params = route.pattern().match(path);
            if (params == null) {
                continue;
            }
            if (route.matchesMethod(method)) {
                if (best == null || route.pattern().literalSegments() > best.pattern().literalSegments()) {
                    best = route;
                    bestParams = params;
                }
            } else {
                allowed.add(route.method());
            }
        }

        if (best != null) {
            return MatchResult.found(best, bestParams);
        }
        if (!allowed.isEmpty()) {
            if (allowed.contains(HttpMethod.GET)) {
                allowed.add(HttpMethod.HEAD);
            }
            return MatchResult.methodNotAllowed(allowed);
        }
        return MatchResult.notFound();
    }

    /** Esito del matching di una richiesta. */
    public static final class MatchResult {

        private final Route route;
        private final Map<String, String> pathParams;
        private final Set<HttpMethod> allowedMethods;

        private MatchResult(Route route, Map<String, String> pathParams, Set<HttpMethod> allowedMethods) {
            this.route = route;
            this.pathParams = pathParams;
            this.allowedMethods = allowedMethods;
        }

        static MatchResult found(Route route, Map<String, String> params) {
            return new MatchResult(route, params, Set.of());
        }

        static MatchResult methodNotAllowed(Set<HttpMethod> allowed) {
            return new MatchResult(null, Map.of(), allowed);
        }

        static MatchResult notFound() {
            return new MatchResult(null, Map.of(), Set.of());
        }

        public boolean found() {
            return route != null;
        }

        public Route route() {
            return route;
        }

        public Map<String, String> pathParams() {
            return pathParams;
        }

        public boolean methodNotAllowed() {
            return route == null && !allowedMethods.isEmpty();
        }

        public Set<HttpMethod> allowedMethods() {
            return allowedMethods;
        }

        public String allowHeader() {
            return String.join(", ", allowedMethods.stream().map(Enum::name).toArray(String[]::new));
        }
    }
}
