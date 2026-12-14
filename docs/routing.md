# Routing

[← Architettura MVC](architettura.md) · [Indice](index.md) · [Controller →](controller.md)

Una **rotta** associa un metodo HTTP e un percorso a un gestore (`Handler`).
Il router è in `mvc.http.Router` e viene alimentato dalle annotazioni dei
controller o direttamente da `MvcApplication`.

## Rotte dichiarate nei controller

```java
@Controller
public class TaskController {

    @GetMapping("/tasks")
    public String index(Model model) { ... }

    @PostMapping("/tasks")
    public String create(@FormParam("title") String title) { ... }

    @GetMapping("/tasks/{id}")
    public String show(@PathParam("id") int id, Model model) { ... }

    @PostMapping("/tasks/{id}/delete")
    public String delete(@PathParam("id") int id) { ... }
}
```

Annotazioni disponibili:

| Annotazione | Metodo HTTP |
|---|---|
| `@GetMapping` | GET |
| `@PostMapping` | POST |
| `@PutMapping` | PUT |
| `@PatchMapping` | PATCH |
| `@DeleteMapping` | DELETE |

Il valore è il percorso (default `"/"`). I metodi devono essere **pubblici**.
Le annotazioni sono descritte in [Riferimento API](riferimento-api.md).

## Rotte dichiarate a mano

Utile per endpoint piccoli o per sperimentare:

```java
MvcApplication.create(8080)
    .get("/health", (request, response) -> response.json("{\"status\":\"ok\"}"))
    .post("/echo", (request, response) -> response.text(request.body()))
    .start();
```

I metodi disponibili sono `route`, `get`, `post`, `put`, `patch`, `delete`
([Configurazione](configurazione.md)).

## Parametri nel percorso

Un segmento tra graffe cattura **un** segmento:

```text
/tasks/{id}        → /tasks/42          id = "42"
/tasks/{id}/edit   → /tasks/42/edit     id = "42"
```

Il valore è disponibile con `@PathParam("id")` ([Parametri](parametri.md)) o
`request.pathParam("id")` ([Richiesta e risposta](request-response.md)).

Non ci sono wildcard o parametri opzionali: se ti serve un percorso più
libero puoi registrare un `Handler` che legga `request.path()`
([Estendere](estendere.md)).

## Precedenza e normalizzazione

- Gli slash finali sono ignorati: `/tasks/` equivale a `/tasks` (ma `/` resta
  la radice).
- Se più rotte corrispondono, vince quella con più **segmenti fissi**:

  ```text
  /users/me      (2 segmenti fissi)  ← vince su /users/{id}
  /users/{id}    (1 segmento fisso)
  ```

- A parità di specificità vince la rotta registrata prima.

## Cosa succede quando non c'è match

1. Se il percorso è servito da un file statico, si risponde con il file
   ([File statici](file-statici.md)).
2. Se il percorso esiste ma con un altro metodo HTTP: **405** con header
   `Allow`; per `OPTIONS` si risponde **204** con `Allow`.
3. Altrimenti **404** ([Errori](errori.md)).

Le richieste `HEAD` sono gestite come `GET`, ma senza corpo nella risposta.

## Esempio completo

```java
@Controller
public class ApiController {

    @GetMapping("/api/tasks/{id}")
    public Object task(@PathParam("id") int id, Response response) {
        Optional<Task> task = repository.find(id);
        if (task.isEmpty()) {
            response.status(404);
            return Map.of("error", "Attività non trovata", "id", id);
        }
        return task.get();   // serializzato come JSON
    }
}
```

Vedi anche: [Parametri](parametri.md), [Errori](errori.md),
[La demo TaskFlow](esempio-demo.md).
