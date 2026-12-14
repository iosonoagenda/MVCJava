package mvc.http;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Percorso di una rotta con variabili, ad esempio {@code /tasks/{id}}.
 * Le variabili catturano un singolo segmento del percorso.
 */
public final class PathPattern {

    private final String pattern;
    private final String[] segments;
    private final int literalSegments;

    private PathPattern(String pattern) {
        this.pattern = normalize(pattern);
        this.segments = split(this.pattern);
        int literals = 0;
        for (String segment : segments) {
            if (!isVariable(segment)) {
                literals++;
            }
        }
        this.literalSegments = literals;
    }

    public static PathPattern of(String pattern) {
        return new PathPattern(pattern);
    }

    public String pattern() {
        return pattern;
    }

    /** Numero di segmenti fissi: serve a preferire le rotte più specifiche. */
    public int literalSegments() {
        return literalSegments;
    }

    /**
     * Confronta il percorso con il pattern.
     *
     * @return le variabili estratte, oppure {@code null} se non corrisponde
     */
    public Map<String, String> match(String path) {
        String[] parts = split(normalize(path));
        if (parts.length != segments.length) {
            return null;
        }
        Map<String, String> params = new LinkedHashMap<>();
        for (int i = 0; i < segments.length; i++) {
            String segment = segments[i];
            if (isVariable(segment)) {
                String name = segment.substring(1, segment.length() - 1);
                if (parts[i].isEmpty()) {
                    return null;
                }
                params.put(name, parts[i]);
            } else if (!segment.equals(parts[i])) {
                return null;
            }
        }
        return params;
    }

    private static boolean isVariable(String segment) {
        return segment.length() > 2 && segment.startsWith("{") && segment.endsWith("}");
    }

    private static String normalize(String path) {
        if (path == null || path.isEmpty()) {
            return "/";
        }
        String normalized = path.startsWith("/") ? path : "/" + path;
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private static String[] split(String path) {
        if (path.equals("/")) {
            return new String[0];
        }
        return path.substring(1).split("/", -1);
    }
}
