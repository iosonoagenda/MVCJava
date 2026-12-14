package demo.controller;

import demo.model.TaskRepository;
import mvc.annotations.Controller;
import mvc.annotations.GetMapping;
import mvc.core.Model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
public class HomeController {

    private final TaskRepository repository;

    public HomeController(TaskRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.add("title", "Home");
        model.add("now", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        model.add("total", repository.findAll().size());
        model.add("pending", repository.pendingCount());
        return "home/index";
    }
}
