# Estendere il framework

[← Configurazione](configurazione.md) · [Indice](index.md) · [La demo TaskFlow →](esempio-demo.md)

Il framework è progettato per essere piccolo e modificabile. Ecco i punti di
estensione principali.

## 1. Una View personalizzata

Implementa `mvc.core.View` per generare qualsiasi formato. Esempio CSV:

```java
package myapp.view;

import demo.model.Task;
import mvc.core.Model;
import mvc.core.View;
import mvc.http.Request;
import mvc.http.Response;

import java.util.List;

public final class CsvView implements View {

    private final List<Task> tasks;

    public CsvView(List<Task> tasks) {
        this.tasks = tasks;
    }

    @Override
    public void render(Request request, Response response, Model model) {
        StringBuilder csv = new StringBuilder("id,title,done\n");
        for (Task task : tasks) {
            csv.append(task.id()).append(',')
               .append('"').append(task.title().replace("\"", "\"\"")).append('"').append(',')
               .append(task.done()).append('\n');
        }
        response.contentType("text/csv; charset=utf-8").send(csv.toString());
    }
}
```

Il controller la restituisce direttamente:

```java
@GetMapping("/tasks.csv")
public View export() {
    return new CsvView(repository.findAll());
}
```

(`View` è un valore restituito riconosciuto, vedi [Controller](controller.md).)

## 2. Un ViewResolver personalizzato

`ViewResolver` è un'interfaccia funzionale: puoi comporla con quella standard.

```java
ViewResolver templates = new TemplateViewResolver(Path.of("views"));

MvcApplication.create(8080)
    .views(name -> name.equals("speciale")
            ? new MySpecialView()
            : templates.resolve(name))
    .start();
```

Oppure implementa una classe che decide in base al suffisso (`".csv"`,
`".xml"`, …).

## 3. Handler diretti

Per endpoint fuori dallo schema controller/vista:

```java
MvcApplication.create(8080)
    .get("/robots.txt", (request, response) ->
            response.text("User-agent: *\nDisallow:\n"))
    .post("/webhook", (request, response) -> {
        String body = request.body();
        // verifica firma, elabora, ...
        response.status(202).text("ok");
    })
    .start();
```

Un `Handler` è un'interfaccia funzionale:

```java
void handle(Request request, Response response) throws Exception;
```

## 4. Binding personalizzato

Se ti serve un tipo di parametro nuovo (es. un oggetto costruito da più campi),
puoi:

1. ricevere i parametri come `String` e costruire l'oggetto nel controller;
2. scrivere un `Handler` che legge le annotazioni del tuo metodo e invoca il
   controller a mano;
3. usare `ControllerMethod` come mattoncino e avvolgerlo:

```java
Method method = MyController.class.getMethod("save", MyForm.class);
Handler base = new ControllerMethod(controller, method, resolver);
Handler wrapper = (request, response) -> {
    MyForm form = MyForm.from(request.form());
    // ... invocazione personalizzata
    base.handle(request, response);
};
router.route(HttpMethod.POST, "/save", wrapper);
```

Il binding standard è descritto in [Parametri](parametri.md).

## 5. JSON e conversioni

`mvc.util.Json` e `mvc.util.Converter` sono utility statiche: puoi usarle nei
tuoi componenti ma non sono sostituibili dalla configurazione. Se ti serve un
serializzatore diverso, restituisci una `String` già serializzata con
`response.json(...)` ([JSON](json.md)).

## Buone pratiche

- **Controller sottili**: leggono la richiesta, chiamano servizi/repository,
  scelgono la vista.
- **Logica nei servizi/repository**, non nei template.
- **Viste stupide**: niente accesso a database, solo dati del modello.
- **Errori espliciti**: usa status e pagine di errore coerenti
  ([Errori](errori.md)).
- **Aggiungi test**: `test/FrameworkTest.java` è un buon modello.

Vedi anche: [Modello e viste](modello-e-viste.md), [Routing](routing.md),
[Riferimento API](riferimento-api.md).
