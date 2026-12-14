package demo;

import demo.controller.ApiController;
import demo.controller.HomeController;
import demo.controller.TaskController;
import demo.model.TaskRepository;
import mvc.MvcApplication;

import java.nio.file.Path;

/** Avvia l'applicazione demo sulla porta 8080 (o quella passata con {@code --port}). */
public final class DemoApplication {

    private DemoApplication() {
    }

    public static void main(String[] args) throws Exception {
        int port = 8080;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--port")) {
                port = Integer.parseInt(args[i + 1]);
            }
        }

        TaskRepository repository = new TaskRepository();
        MvcApplication.create(port)
                .views(Path.of("views"))
                .staticFiles(Path.of("public"))
                .controllers(
                        new HomeController(repository),
                        new TaskController(repository),
                        new ApiController(repository))
                .start();

        System.out.println("Demo: http://localhost:" + port);
        System.out.println("API:  http://localhost:" + port + "/api/tasks");
    }
}
