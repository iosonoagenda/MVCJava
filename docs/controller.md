# Controller

[← Routing](routing.md) · [Indice](index.md) · [Parametri →](parametri.md)

Un controller è una classe normale i cui metodi pubblici annotati reagiscono
alle richieste. Non c'è da estendere nessuna classe base: basta `@Controller`
(che è un marcatore documentativo) e le annotazioni di mapping.

```java
@Controller
public class HomeController {

    private final TaskRepository repository;

    // dependency injection fatta a mano, nel costruttore
    public HomeController(TaskRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.add("title", "Home");
        model.add("pending", repository.pendingCount());
        return "home/index";
    }
}
```

Registri i controller all'avvio:

```java
MvcApplication.create(8080)
    .controllers(new HomeController(repository), new TaskController(repository))
    .start();
```

## Parametri del metodo

Puoi ricevere, in qualsiasi ordine ([Parametri](parametri.md)):

| Dichiarazione | Valore iniettato |
|---|---|
| `Request request` | la richiesta HTTP |
| `Response response` | la risposta da modificare |
| `Model model` | il modello per la vista |
| `@PathParam("id") int id` | variabile del percorso, convertita |
| `@QueryParam("q") String q` | parametro della query string |
| `@FormParam("title") String t` | campo di un form urlencoded |
| `@Body String body` | corpo grezzo (`String` o `byte[]`) |

Tipi `int`, `long`, `double`, `boolean`, `UUID`, `LocalDate`, `LocalDateTime`,
enum e altri sono convertiti automaticamente; se la conversione fallisce si
ottiene **400 Bad Request** ([Errori](errori.md)).

## Valore restituito

| Tipo restituito | Comportamento |
|---|---|
| `String` | nome della vista (`"tasks/index"` → `views/tasks/index.html`) |
| `String` che inizia con `redirect:` | redirect 302 (`"redirect:/tasks"`) |
| `ModelAndView` | vista + modello espliciti |
| `View` | la vista viene renderizzata direttamente |
| `byte[]` | corpo grezzo della risposta |
| `null` o `void` | nessuna azione: il controller ha già scritto la risposta |
| qualsiasi altro oggetto (`Map`, `List`, record, POJO…) | serializzato come JSON ([JSON](json.md)) |

Esempi:

```java
@GetMapping("/tasks")
public String index(Model model) { ... return "tasks/index"; }

@PostMapping("/tasks")
public String create(@FormParam("title") String title) {
    repository.add(title);
    return "redirect:/tasks";          // Post/Redirect/Get
}

@GetMapping("/api/tasks")
public List<Task> tasks() { return repository.findAll(); }   // JSON

@GetMapping("/raw")
public void raw(Response response) {
    response.status(418).text("Tè, nessuno?");
}
```

## Errori nel controller

Un'eccezione non gestita diventa una pagina **500**
([Errori](errori.md)). Se vuoi un codice diverso, modifica la risposta e
restituisci una vista:

```java
@GetMapping("/tasks/{id}")
public String show(@PathParam("id") int id, Model model, Response response) {
    Optional<Task> task = repository.find(id);
    if (task.isEmpty()) {
        response.status(404);
        model.add("status", 404).add("message", "Attività non trovata");
        return "errors/404";
    }
    model.add("task", task.get());
    return "tasks/show";
}
```

Vedi anche: [Routing](routing.md), [Modello e viste](modello-e-viste.md),
[La demo TaskFlow](esempio-demo.md).
