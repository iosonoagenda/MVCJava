package demo.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Una attività da fare. Un record immutabile: il toggle crea una nuova istanza. */
public record Task(int id, String title, boolean done, LocalDateTime createdAt) {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Task toggled() {
        return new Task(id, title, !done, createdAt);
    }

    /** Etichetta già formattata, comoda nei template: {@code {{this.createdAtLabel}}}. */
    public String createdAtLabel() {
        return createdAt.format(DATE);
    }
}
