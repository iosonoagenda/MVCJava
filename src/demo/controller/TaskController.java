package demo.controller;

import demo.model.Task;
import demo.model.TaskRepository;
import mvc.annotations.Controller;
import mvc.annotations.FormParam;
import mvc.annotations.GetMapping;
import mvc.annotations.PathParam;
import mvc.annotations.PostMapping;
import mvc.annotations.QueryParam;
import mvc.core.Model;
import mvc.http.Request;
import mvc.http.Response;

import java.util.List;
import java.util.Optional;

@Controller
public class TaskController {

    private final TaskRepository repository;

    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/tasks")
    public String index(@QueryParam("q") String query, Model model) {
        List<Task> tasks = query == null || query.isBlank()
                ? repository.findAll()
                : repository.search(query);
        model.add("title", "Attività");
        model.add("tasks", tasks);
        model.add("q", query == null ? "" : query);
        model.add("pending", tasks.stream().filter(task -> !task.done()).count());
        return "tasks/index";
    }

    @GetMapping("/tasks/new")
    public String createForm(Model model) {
        model.add("title", "Nuova attività");
        return "tasks/form";
    }

    @PostMapping("/tasks")
    public String create(@FormParam("title") String title, Request request) {
        if (title == null || title.isBlank()) {
            request.flash("error", "Il titolo è obbligatorio");
            return "redirect:/tasks/new";
        }
        Task task = repository.add(title.trim());
        request.flash("success", "Attività #" + task.id() + " creata");
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/{id}")
    public String show(@PathParam("id") int id, Model model, Response response, Request request) {
        Optional<Task> task = repository.find(id);
        if (task.isEmpty()) {
            response.status(404);
            model.add("title", "404 · Attività non trovata");
            model.add("status", 404);
            model.add("message", "Attività #" + id + " non trovata");
            model.add("path", request.path());
            return "errors/404";
        }
        model.add("title", "Attività #" + id);
        model.add("task", task.get());
        return "tasks/show";
    }

    @PostMapping("/tasks/{id}/toggle")
    public String toggle(@PathParam("id") int id, Request request) {
        if (repository.toggle(id)) {
            request.flash("success", "Stato dell'attività #" + id + " aggiornato");
        } else {
            request.flash("error", "Attività #" + id + " non trovata");
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String delete(@PathParam("id") int id, Request request) {
        if (repository.delete(id)) {
            request.flash("success", "Attività #" + id + " eliminata");
        } else {
            request.flash("error", "Attività #" + id + " non trovata");
        }
        return "redirect:/tasks";
    }
}
