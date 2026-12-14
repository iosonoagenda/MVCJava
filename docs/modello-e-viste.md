# Modello e viste

[← Parametri](parametri.md) · [Indice](index.md) · [Template engine →](template-engine.md)

## Model

`mvc.core.Model` è una mappa ordinata di attributi che il controller passa alla
vista:

```java
model.add("title", "Attività")
     .add("tasks", repository.findAll())
     .add("pending", repository.pendingCount());
```

| Metodo | Descrizione |
|---|---|
| `add(name, value)` | aggiunge un attributo (concatenabile) |
| `addAll(map)` | aggiunge tutti gli attributi |
| `get(name)` | legge un attributo |
| `contains(name)` | verifica la presenza |
| `asMap()` | vista non modificabile |
| `size()`, `isEmpty()` | dimensione |

Nel template gli attributi sono accessibili con `{{name}}`
([Template engine](template-engine.md)).

## ModelAndView

Quando vuoi restituire insieme modello e vista:

```java
@GetMapping("/tasks/{id}")
public ModelAndView show(@PathParam("id") int id) {
    Task task = repository.find(id).orElseThrow();
    return new ModelAndView("tasks/show", new Model().add("task", task));
}
```

È equivalente a restituire una `String` dopo aver popolato il `Model` ricevuto
come parametro; il modello passato dal controller e quello di `ModelAndView`
vengono uniti (vince `ModelAndView`).

## View e ViewResolver

```java
public interface View {
    void render(Request request, Response response, Model model) throws Exception;
}

public interface ViewResolver {
    View resolve(String name);   // null se non esiste
}
```

Il `ControllerMethod` usa il `ViewResolver` configurato per trasformare il nome
restituito dal controller in una `View`.

## TemplateViewResolver

L'implementazione predefinita cerca file dentro `views/`:

| Nome vista | File |
|---|---|
| `"home/index"` | `views/home/index.html` |
| `"tasks/show"` | `views/tasks/show.html` |
| `"errors/404"` | `views/errors/404.html` |
| `"hello"` | `views/hello.html` |

I partial si cercano in `views/partials/` (prima) e poi nella radice:

```text
{{> header}}   → views/partials/header.html
```

La radice è configurabile:

```java
MvcApplication.create(8080)
    .views(Path.of("src/main/resources/templates"))
    .start();
```

Puoi anche fornire un resolver personalizzato ([Estendere](estendere.md)):

```java
.views(name -> name.equals("speciale") ? new MyView() : null)
```

## Redirect

Un controller può restituire:

```java
return "redirect:/tasks";
```

Il dispatcher risponde con `302` e header `Location`. Per mostrare un messaggio
dopo il redirect usa i messaggi flash ([Sessioni e flash](sessioni-e-flash.md)).

## Rendering diretto

Se restituisci una `View`, viene renderizzata subito:

```java
@GetMapping("/export")
public View export() {
    return new CsvView(repository.findAll());   // vista personalizzata
}
```

Un esempio completo è in [Estendere](estendere.md).

## Errori

Le viste di errore seguono la stessa convenzione:

- `views/errors/404.html`
- `views/errors/500.html`
- `views/error.html` come fallback

Se non esistono, il framework risponde con testo semplice
([Errori](errori.md)).

Vedi anche: [Template engine](template-engine.md),
[Controller](controller.md), [Riferimento API](riferimento-api.md).
