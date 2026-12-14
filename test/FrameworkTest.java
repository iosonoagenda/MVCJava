import mvc.MvcApplication;
import mvc.core.Model;
import mvc.http.HttpMethod;
import mvc.http.PathPattern;
import mvc.http.Router;
import mvc.template.TemplateEngine;
import mvc.util.Converter;
import mvc.util.Json;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

/** Test minimale del framework, eseguibile con {@code make test}. */
public final class FrameworkTest {

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        testTemplateEngine();
        testPathPattern();
        testRouter();
        testJson();
        testConverter();
        testHttpServer();

        System.out.println();
        System.out.println(passed + " test superati, " + failed + " falliti");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testTemplateEngine() {
        section("TemplateEngine");
        TemplateEngine engine = new TemplateEngine();
        Model model = new Model()
                .add("name", "<Ada>")
                .add("items", List.of(Map.of("title", "Uno"), Map.of("title", "Due")))
                .add("empty", List.of());

        String output = engine.render("""
                Ciao {{name}}!
                {{#if name}}presente{{else}}assente{{/if}}
                {{#each items}}[{{@index}}:{{this.title}}]{{/each}}
                {{#if empty}}no{{else}}vuoto{{/if}}
                {{{name}}}
                {{#unless name}}assente{{/unless}}
                {{#unless empty}}non vuoto{{/unless}}
                """, model);

        check("variabile con escape HTML", output.contains("Ciao &lt;Ada&gt;!"));
        check("blocco if", output.contains("presente"));
        check("ciclo each con @index", output.contains("[0:Uno][1:Due]"));
        check("else di if", output.contains("vuoto"));
        check("variabile raw", output.contains("<Ada>"));
        check("unless con condizione vera", !output.contains("assente"));
        check("unless con condizione falsa", output.contains("non vuoto"));

        String partial = engine.render("A {{> inner}} Z", new Model().add("x", "X"),
                name -> name.equals("inner") ? "{{x}}" : "");
        check("partial", partial.equals("A X Z"));

        check("commento ignorato", engine.render("a{{! ciao }}b", new Model()).equals("ab"));
    }

    private static void testPathPattern() {
        section("PathPattern");
        PathPattern pattern = PathPattern.of("/tasks/{id}/");
        Map<String, String> params = pattern.match("/tasks/42");
        check("match con variabile", params != null && "42".equals(params.get("id")));
        check("segmenti mancanti", pattern.match("/tasks") == null);
        check("segmento fisso diverso", pattern.match("/altro/42") == null);
        check("trailing slash normalizzato", pattern.match("/tasks/42/") != null);
    }

    private static void testRouter() {
        section("Router");
        Router router = new Router();
        router.get("/users/{id}", (request, response) -> {
        });
        router.get("/users/me", (request, response) -> {
        });

        Router.MatchResult match = router.match(HttpMethod.GET, "/users/7");
        check("rotta trovata", match.found() && "7".equals(match.pathParams().get("id")));

        Router.MatchResult specific = router.match(HttpMethod.GET, "/users/me");
        check("rotta più specifica preferita", specific.found()
                && specific.route().pattern().pattern().equals("/users/me"));

        Router.MatchResult wrongMethod = router.match(HttpMethod.POST, "/users/7");
        check("405 metodo non consentito", wrongMethod.methodNotAllowed());
        check("Allow contiene GET", wrongMethod.allowedMethods().contains(HttpMethod.GET));

        check("404 percorso sconosciuto", !router.match(HttpMethod.GET, "/nope").found());
    }

    private static void testJson() {
        section("Json");
        check("null", Json.write(null).equals("null"));
        check("stringa con escape", Json.write("a\"b").equals("\"a\\\"b\""));
        check("booleano", Json.write(true).equals("true"));

        String object = Json.write(Map.of("name", "Ada", "tags", List.of("a", "b")));
        check("oggetto", object.contains("\"name\":\"Ada\""));
        check("array", object.contains("\"tags\":[\"a\",\"b\"]"));
    }

    private static void testConverter() {
        section("Converter");
        check("int", Converter.convert("42", int.class).equals(42));
        check("boolean on", Converter.convert("on", boolean.class).equals(true));
        check("string", Converter.convert("ABC", String.class).equals("ABC"));
        check("null non primitivo", Converter.convert(null, Integer.class) == null);
        try {
            Converter.convert("x", int.class);
            check("conversione invalida", false);
        } catch (IllegalArgumentException expected) {
            check("conversione invalida", true);
        }
        try {
            Converter.convert(null, int.class);
            check("primitivo mancante", false);
        } catch (IllegalArgumentException expected) {
            check("primitivo mancante", true);
        }
    }

    private static void testHttpServer() throws Exception {
        section("Server HTTP");
        MvcApplication app = MvcApplication.create(0)
                .views(name -> null)
                .get("/ping", (request, response) -> response.json("{\"pong\":true}"))
                .get("/hello/{name}", (request, response) ->
                        response.html("<h1>Ciao " + request.pathParam("name") + "</h1>"));
        app.start();
        try {
            int port = app.port();
            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> ping = client.send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/ping")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            check("GET /ping 200", ping.statusCode() == 200);
            check("GET /ping body", ping.body().contains("pong"));
            check("GET /ping content type", ping.headers().firstValue("content-type")
                    .orElse("").startsWith("application/json"));

            HttpResponse<String> hello = client.send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/hello/Ada")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            check("path param via HTTP", hello.body().contains("Ciao Ada"));

            HttpResponse<String> missing = client.send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/missing")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            check("404 via HTTP", missing.statusCode() == 404);

            HttpResponse<String> wrongMethod = client.send(
                    HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/ping"))
                            .POST(HttpRequest.BodyPublishers.noBody()).build(),
                    HttpResponse.BodyHandlers.ofString());
            check("405 via HTTP", wrongMethod.statusCode() == 405);
            check("header Allow", wrongMethod.headers().firstValue("allow").orElse("").contains("GET"));
        } finally {
            app.stop();
        }
    }

    private static void section(String name) {
        System.out.println();
        System.out.println("== " + name + " ==");
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  [ok]   " + name);
        } else {
            failed++;
            System.out.println("  [FAIL] " + name);
        }
    }
}
