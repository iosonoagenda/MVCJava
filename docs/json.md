# JSON

[← Sessioni e flash](sessioni-e-flash.md) · [Indice](index.md) · [File statici →](file-statici.md)

## JSON automatico dai controller

Se un metodo controller restituisce un oggetto che non è una vista, il
framework lo serializza e risponde con `application/json`:

```java
@Controller
public class ApiController {

    @GetMapping("/api/tasks")
    public List<Task> tasks() {
        return repository.findAll();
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

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        return Map.of("status", "ok", "time", LocalDateTime.now().toString());
    }
}
```

Risposta di `/api/tasks` da [La demo TaskFlow](esempio-demo.md):

```json
[{"id":1,"title":"Esplorare il framework MVC","done":false,"createdAt":"2026-12-14T11:21:18.797624893"}]
```

Vedi [Controller](controller.md) per la tabella completa dei valori restituiti.

## L'utility Json

Puoi serializzare a mano quando ti serve una stringa JSON:

```java
import mvc.util.Json;

String body = Json.write(Map.of("ok", true, "items", List.of(1, 2, 3)));
response.json(body);
```

`Json.write(Object)` supporta:

| Tipo | Risultato |
|---|---|
| `null` | `null` |
| `String`, `Character`, enum | stringa JSON |
| `Number`, `Boolean` | valore (NaN/Infinity → `null`) |
| `Map` | oggetto (chiavi convertite in stringa) |
| `Iterable`, array | array |
| `Optional` | valore contenuto o `null` |
| `java.time.*`, `Date` | stringa con `toString()` |
| `record` | oggetto con i componenti del record |
| POJO | oggetto con getter `getX`/`isX` o campi pubblici |

## Cicli e profondità

La serializzazione tiene traccia degli oggetti già visitati sul percorso:

- un riferimento ciclico diventa `null`;
- oltre 32 livelli viene lanciata `IllegalArgumentException` (che diventa una
  pagina 500, [Errori](errori.md)).

## Parsing JSON

Il framework **non** include un parser: `@Body` consegna il testo grezzo
([Parametri](parametri.md)). Puoi:

1. usare una libreria esterna mettendo il jar in `lib/` (VS Code lo aggiunge
   automaticamente al classpath);
2. scrivere un parser minimale tuo;
3. evitare JSON in ingresso e usare form o query string.

```java
@PostMapping("/api/echo")
public String echo(@Body String body) {
    return body;   // rimandato al client così com'è
}
```

Vedi anche: [Parametri](parametri.md), [La demo TaskFlow](esempio-demo.md),
[Riferimento API](riferimento-api.md).
