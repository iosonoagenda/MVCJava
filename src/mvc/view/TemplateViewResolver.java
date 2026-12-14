package mvc.view;

import mvc.core.View;
import mvc.template.TemplateEngine;
import mvc.template.TemplateException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Cerca le viste come file dentro una cartella (di default {@code views}),
 * appoggiandosi al {@link TemplateEngine}. I partial sono file dentro
 * {@code views/partials/}.
 */
public final class TemplateViewResolver implements ViewResolver {

    private final Path root;
    private final String suffix;
    private final TemplateEngine engine;

    public TemplateViewResolver(Path root) {
        this(root, ".html", new TemplateEngine());
    }

    public TemplateViewResolver(Path root, String suffix, TemplateEngine engine) {
        this.root = Objects.requireNonNull(root, "root").toAbsolutePath().normalize();
        this.suffix = suffix == null || suffix.isEmpty() ? "" : suffix;
        this.engine = engine == null ? new TemplateEngine() : engine;
    }

    public Path root() {
        return root;
    }

    @Override
    public View resolve(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        Path file = fileFor(name);
        if (file == null || !Files.isRegularFile(file)) {
            return null;
        }
        return new TemplateView(file, engine, this::partial);
    }

    private Path fileFor(String name) {
        String relative = name.startsWith("/") ? name.substring(1) : name;
        if (!suffix.isEmpty() && !relative.endsWith(suffix)) {
            relative += suffix;
        }
        Path file = root.resolve(relative).normalize();
        return file.startsWith(root) ? file : null;
    }

    private String partial(String name) {
        Path file = fileFor("partials/" + name);
        if (file == null || !Files.isRegularFile(file)) {
            file = fileFor(name);
        }
        if (file == null || !Files.isRegularFile(file)) {
            throw new TemplateException("Partial non trovato: " + name);
        }
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new TemplateException("Impossibile leggere il partial: " + name, e);
        }
    }
}
