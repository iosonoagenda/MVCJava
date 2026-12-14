package mvc.view;

import mvc.core.Model;
import mvc.core.View;
import mvc.http.Request;
import mvc.http.Response;
import mvc.template.TemplateEngine;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;

/** Vista basata su un file di template renderizzato dal {@link TemplateEngine}. */
public final class TemplateView implements View {

    private final Path file;
    private final TemplateEngine engine;
    private final Function<String, String> partialResolver;

    public TemplateView(Path file, TemplateEngine engine, Function<String, String> partialResolver) {
        this.file = file;
        this.engine = engine;
        this.partialResolver = partialResolver;
    }

    public Path file() {
        return file;
    }

    @Override
    public void render(Request request, Response response, Model model) throws Exception {
        String template = Files.readString(file, StandardCharsets.UTF_8);
        String html = engine.render(template, model, partialResolver);
        response.html(html);
    }
}
