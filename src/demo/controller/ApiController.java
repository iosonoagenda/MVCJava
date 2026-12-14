package demo.controller;

import demo.model.Task;
import demo.model.TaskRepository;
import mvc.annotations.Controller;
import mvc.annotations.GetMapping;
import mvc.annotations.PathParam;
import mvc.annotations.QueryParam;
import mvc.http.Response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * API JSON: i metodi restituiscono oggetti che il framework serializza
 * automaticamente come JSON.
 */
@Controller
public class ApiController {

    private final TaskRepository repository;

    public ApiController(TaskRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of("status", "ok", "time", LocalDateTime.now().toString());
    }

    @GetMapping("/api/tasks")
    public List<Task> tasks(@QueryParam("q") String query) {
        return query == null || query.isBlank() ? repository.findAll() : repository.search(query);
    }

    @GetMapping("/api/tasks/{id}")
    public Object task(@PathParam("id") int id, Response response) {
        Optional<Task> task = repository.find(id);
        if (task.isEmpty()) {
            response.status(404);
            return Map.of("error", "Attività non trovata", "id", id);
        }
        return task.get();
    }
}
