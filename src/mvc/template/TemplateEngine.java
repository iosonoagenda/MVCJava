package mvc.template;

import mvc.core.Model;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * Motore di template minimale ispirato a Mustache/Handlebars.
 *
 * <p>Sintassi supportata:</p>
 * <ul>
 *   <li>{@code {{nome}}} espressione con escape HTML</li>
 *   <li>{@code {{{nome}}}} espressione senza escape</li>
 *   <li>{@code {{#if condizione}}} ... {{else}} ... {{/if}}</li>
 *   <li>{@code {{#unless condizione}}} ... {{/unless}}</li>
 *   <li>{@code {{#each lista}}} ... {{/each}} con {@code this}, {@code @index},
 *       {@code @key}, {@code @first}, {@code @last}</li>
 *   <li>{@code {{> partial}}} inclusione di un partial</li>
 *   <li>{@code {{! commento}}}</li>
 * </ul>
 */
public final class TemplateEngine {

    private static final int MAX_PARTIAL_DEPTH = 20;

    /** Renderizza un template senza partial. */
    public String render(String template, Model model) {
        return render(template, model, name -> {
            throw new TemplateException("Nessun resolver configurato per il partial: " + name);
        });
    }

    /** Renderizza un template risolvendo i partial con la funzione indicata. */
    public String render(String template, Model model, Function<String, String> partialResolver) {
        if (template == null) {
            return "";
        }
        List<Node> nodes = parse(tokenize(template));
        RenderContext context = new RenderContext(
                model == null ? new Model() : model,
                partialResolver == null
                        ? name -> {
                            throw new TemplateException("Nessun resolver configurato per il partial: " + name);
                        }
                        : partialResolver);
        StringBuilder out = new StringBuilder(template.length());
        for (Node node : nodes) {
            node.render(context, out);
        }
        return out.toString();
    }

    // ------------------------------------------------------------------ token

    private enum Kind { TEXT, VARIABLE, RAW, BLOCK_OPEN, BLOCK_ELSE, BLOCK_CLOSE, PARTIAL, COMMENT }

    private record Token(Kind kind, String text) {
    }

    private static List<Token> tokenize(String template) {
        List<Token> tokens = new ArrayList<>();
        int position = 0;
        while (position < template.length()) {
            int start = template.indexOf("{{", position);
            if (start < 0) {
                addText(tokens, template.substring(position));
                break;
            }
            if (start > position) {
                addText(tokens, template.substring(position, start));
            }
            boolean triple = template.startsWith("{{{", start);
            String close = triple ? "}}}" : "}}";
            int contentStart = start + (triple ? 3 : 2);
            int end = template.indexOf(close, contentStart);
            if (end < 0) {
                addText(tokens, template.substring(start));
                break;
            }
            String content = template.substring(contentStart, end).trim();
            position = end + close.length();

            if (triple) {
                if (!content.isEmpty()) {
                    tokens.add(new Token(Kind.RAW, content));
                }
                continue;
            }
            if (content.isEmpty()) {
                continue;
            }
            char first = content.charAt(0);
            switch (first) {
                case '!' -> tokens.add(new Token(Kind.COMMENT, content));
                case '#' -> tokens.add(new Token(Kind.BLOCK_OPEN, content.substring(1).trim()));
                case '/' -> tokens.add(new Token(Kind.BLOCK_CLOSE, content.substring(1).trim()));
                case '>' -> tokens.add(new Token(Kind.PARTIAL, content.substring(1).trim()));
                default -> {
                    if (content.equals("else")) {
                        tokens.add(new Token(Kind.BLOCK_ELSE, ""));
                    } else {
                        tokens.add(new Token(Kind.VARIABLE, content));
                    }
                }
            }
        }
        return tokens;
    }

    private static void addText(List<Token> tokens, String text) {
        if (!text.isEmpty()) {
            tokens.add(new Token(Kind.TEXT, text));
        }
    }

    // ------------------------------------------------------------------ parser

    private interface Node {
        void render(RenderContext context, StringBuilder out);
    }

    private record TextNode(String text) implements Node {
        @Override
        public void render(RenderContext context, StringBuilder out) {
            out.append(text);
        }
    }

    private record VariableNode(String expression, boolean raw) implements Node {
        @Override
        public void render(RenderContext context, StringBuilder out) {
            Object value = context.resolve(expression);
            if (value == null) {
                return;
            }
            String text = String.valueOf(value);
            out.append(raw ? text : escapeHtml(text));
        }
    }

    private record PartialNode(String name) implements Node {
        @Override
        public void render(RenderContext context, StringBuilder out) {
            context.renderPartial(name, out);
        }
    }

    private record IfNode(String expression, boolean negate, List<Node> body, List<Node> elseBody) implements Node {
        @Override
        public void render(RenderContext context, StringBuilder out) {
            boolean condition = truthy(context.resolve(expression));
            if (negate) {
                condition = !condition;
            }
            for (Node node : condition ? body : elseBody) {
                node.render(context, out);
            }
        }
    }

    private record LoopItem(Object value, Object key) {
    }

    private record EachNode(String expression, List<Node> body, List<Node> elseBody) implements Node {
        @Override
        public void render(RenderContext context, StringBuilder out) {
            Object value = context.resolve(expression);
            if (value instanceof Optional<?> optional) {
                value = optional.orElse(null);
            }
            List<LoopItem> items = new ArrayList<>();
            if (value instanceof Map<?, ?> map) {
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    items.add(new LoopItem(entry.getValue(), entry.getKey()));
                }
            } else if (value instanceof Iterable<?> iterable) {
                for (Object item : iterable) {
                    items.add(new LoopItem(item, null));
                }
            } else if (value != null && value.getClass().isArray()) {
                int length = Array.getLength(value);
                for (int i = 0; i < length; i++) {
                    items.add(new LoopItem(Array.get(value, i), null));
                }
            } else if (value != null) {
                items.add(new LoopItem(value, null));
            }

            if (items.isEmpty()) {
                for (Node node : elseBody) {
                    node.render(context, out);
                }
                return;
            }
            for (int i = 0; i < items.size(); i++) {
                LoopItem item = items.get(i);
                Map<String, Object> scope = new HashMap<>();
                scope.put("this", item.value());
                scope.put("@index", i);
                scope.put("@first", i == 0);
                scope.put("@last", i == items.size() - 1);
                if (item.key() != null) {
                    scope.put("@key", item.key());
                }
                context.scopes.push(scope);
                try {
                    for (Node node : body) {
                        node.render(context, out);
                    }
                } finally {
                    context.scopes.pop();
                }
            }
        }
    }

    private static List<Node> parse(List<Token> tokens) {
        int[] position = {0};
        List<Node> nodes = parseNodes(tokens, position, List.of());
        if (position[0] < tokens.size()) {
            throw new TemplateException("Token inatteso: " + tokens.get(position[0]));
        }
        return nodes;
    }

    private static List<Node> parseNodes(List<Token> tokens, int[] position, List<String> terminators) {
        List<Node> nodes = new ArrayList<>();
        while (position[0] < tokens.size()) {
            Token token = tokens.get(position[0]);
            if (token.kind() == Kind.BLOCK_CLOSE) {
                String close = "/" + token.text();
                if (terminators.contains(close)) {
                    position[0]++;
                    return nodes;
                }
                throw new TemplateException("Chiusura inattesa: {{" + close + "}}");
            }
            if (token.kind() == Kind.BLOCK_ELSE) {
                if (terminators.contains("else")) {
                    position[0]++;
                    return nodes;
                }
                throw new TemplateException("{{else}} fuori da un blocco");
            }
            position[0]++;
            switch (token.kind()) {
                case TEXT -> nodes.add(new TextNode(token.text()));
                case VARIABLE -> nodes.add(new VariableNode(token.text(), false));
                case RAW -> nodes.add(new VariableNode(token.text(), true));
                case COMMENT -> {
                    // ignora
                }
                case PARTIAL -> nodes.add(new PartialNode(token.text()));
                case BLOCK_OPEN -> nodes.add(parseBlock(tokens, position, token.text()));
                default -> throw new TemplateException("Token inatteso: " + token);
            }
        }
        if (!terminators.isEmpty()) {
            throw new TemplateException("Blocco non chiuso");
        }
        return nodes;
    }

    private static Node parseBlock(List<Token> tokens, int[] position, String header) {
        String name = firstWord(header);
        String expression = header.substring(name.length()).trim();
        if (expression.isEmpty()) {
            throw new TemplateException("Espressione mancante nel blocco {{#" + header + "}}");
        }
        if (name.equals("if") || name.equals("unless")) {
            List<Node> body = parseNodes(tokens, position, List.of("else", "/" + name));
            List<Node> elseBody = List.of();
            if (tokens.get(position[0] - 1).kind() == Kind.BLOCK_ELSE) {
                elseBody = parseNodes(tokens, position, List.of("/" + name));
            }
            return new IfNode(expression, name.equals("unless"), body, elseBody);
        }
        if (name.equals("each")) {
            List<Node> body = parseNodes(tokens, position, List.of("else", "/each"));
            List<Node> elseBody = List.of();
            if (tokens.get(position[0] - 1).kind() == Kind.BLOCK_ELSE) {
                elseBody = parseNodes(tokens, position, List.of("/each"));
            }
            return new EachNode(expression, body, elseBody);
        }
        throw new TemplateException("Blocco sconosciuto: {{#" + name + "}}");
    }

    private static String firstWord(String value) {
        int space = value.indexOf(' ');
        return space < 0 ? value : value.substring(0, space);
    }

    // ------------------------------------------------------------------ render

    private static final class RenderContext {

        private final Model model;
        private final Function<String, String> partialResolver;
        private final Deque<Map<String, Object>> scopes = new ArrayDeque<>();
        private int partialDepth;

        private RenderContext(Model model, Function<String, String> partialResolver) {
            this.model = model;
            this.partialResolver = partialResolver;
        }

        Object resolve(String expression) {
            String value = expression == null ? "" : expression.trim();
            if (value.isEmpty()) {
                return null;
            }
            String[] parts = value.split("\\.");
            Object current = null;
            boolean found = false;

            if (parts[0].equals("@root")) {
                current = model.asMap();
                found = true;
            }
            if (!found) {
                for (Map<String, Object> scope : scopes) {
                    if (scope.containsKey(parts[0])) {
                        current = scope.get(parts[0]);
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                current = model.get(parts[0]);
            }
            for (int i = 1; i < parts.length; i++) {
                current = property(current, parts[i]);
            }
            if (current instanceof Optional<?> optional) {
                current = optional.orElse(null);
            }
            return current;
        }

        void renderPartial(String name, StringBuilder out) {
            if (partialDepth >= MAX_PARTIAL_DEPTH) {
                throw new TemplateException("Troppi partial annidati (possibile ciclo): " + name);
            }
            String template = partialResolver.apply(name);
            if (template == null) {
                throw new TemplateException("Partial non trovato: " + name);
            }
            partialDepth++;
            try {
                for (Node node : parse(tokenize(template))) {
                    node.render(this, out);
                }
            } finally {
                partialDepth--;
            }
        }
    }

    private static Object property(Object target, String name) {
        if (target == null || name == null || name.isEmpty()) {
            return null;
        }
        if (target instanceof Optional<?> optional) {
            return optional.map(value -> property(value, name)).orElse(null);
        }
        if (target instanceof Map<?, ?> map) {
            if (map.containsKey(name)) {
                return map.get(name);
            }
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (String.valueOf(entry.getKey()).equals(name)) {
                    return entry.getValue();
                }
            }
            return null;
        }
        if (name.equals("length") || name.equals("size")) {
            if (target instanceof CharSequence chars) {
                return chars.length();
            }
            if (target instanceof Collection<?> collection) {
                return collection.size();
            }
            if (target instanceof Map<?, ?> sizedMap) {
                return sizedMap.size();
            }
            if (target.getClass().isArray()) {
                return Array.getLength(target);
            }
        }
        if (isIndex(name)) {
            int index = Integer.parseInt(name);
            if (target instanceof List<?> list) {
                return index >= 0 && index < list.size() ? list.get(index) : null;
            }
            if (target.getClass().isArray()) {
                return index >= 0 && index < Array.getLength(target) ? Array.get(target, index) : null;
            }
        }

        Class<?> type = target.getClass();
        String capitalized = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (String methodName : List.of("get" + capitalized, "is" + capitalized, name)) {
            try {
                Method method = type.getMethod(methodName);
                if (method.getParameterCount() == 0 && method.getReturnType() != void.class) {
                    return method.invoke(target);
                }
            } catch (NoSuchMethodException ignored) {
                // prova il prossimo nome
            } catch (ReflectiveOperationException e) {
                throw new TemplateException("Errore leggendo '" + name + "' da " + type.getSimpleName(), e);
            }
        }
        try {
            Field field = type.getField(name);
            return field.get(target);
        } catch (NoSuchFieldException ignored) {
            return null;
        } catch (IllegalAccessException e) {
            throw new TemplateException("Campo non accessibile: " + name, e);
        }
    }

    private static boolean isIndex(String name) {
        for (int i = 0; i < name.length(); i++) {
            if (!Character.isDigit(name.charAt(i))) {
                return false;
            }
        }
        return !name.isEmpty();
    }

    private static boolean truthy(Object value) {
        if (value == null || Boolean.FALSE.equals(value)) {
            return false;
        }
        if (value instanceof CharSequence chars) {
            return !chars.isEmpty();
        }
        if (value instanceof Collection<?> collection) {
            return !collection.isEmpty();
        }
        if (value instanceof Map<?, ?> map) {
            return !map.isEmpty();
        }
        if (value instanceof Optional<?> optional) {
            return optional.isPresent() && truthy(optional.get());
        }
        if (value.getClass().isArray()) {
            return Array.getLength(value) > 0;
        }
        return true;
    }

    private static String escapeHtml(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                case '\'' -> out.append("&#39;");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
