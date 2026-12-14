# Sessioni e flash

[← Richiesta e risposta](request-response.md) · [Indice](index.md) · [JSON →](json.md)

## Sessioni

Le sessioni vivono in memoria nel `SessionManager` e sono identificate dal
cookie `MVC_SESSION` (impostato dal server quando la sessione viene creata).
Scadono dopo **30 minuti** di inattività.

```java
@GetMapping("/counter")
public String counter(Request request, Model model) {
    Session session = request.session();          // crea se non esiste
    Integer visits = (Integer) session.get("visits");
    visits = visits == null ? 1 : visits + 1;
    session.set("visits", visits);
    model.add("visits", visits);
    return "counter";
}
```

API di `Session`:

| Metodo | Descrizione |
|---|---|
| `id()` | identificativo |
| `get(name)` / `getString(name)` | legge un attributo |
| `set(name, value)` | imposta (concatenabile; `null` rimuove) |
| `remove(name)` | rimuove |
| `has(name)` | presenza |
| `attributes()` | vista non modificabile |
| `flash(key, value)` | salva un messaggio flash |
| `consumeFlash()` | legge e svuota i flash |

Da `Request`: `session()`, `sessionOrNull()`, `hasSession()`.

## Messaggi flash

Un messaggio flash vive **una sola richiesta**: è perfetto con il pattern
Post/Redirect/Get per mostrare "Attività creata" dopo un redirect.

```java
@PostMapping("/tasks")
public String create(@FormParam("title") String title, Request request) {
    if (title == null || title.isBlank()) {
        request.flash("error", "Il titolo è obbligatorio");
        return "redirect:/tasks/new";
    }
    repository.add(title);
    request.flash("success", "Attività creata");
    return "redirect:/tasks";
}
```

Alla richiesta successiva il dispatcher legge i flash e li mette nel modello
come mappa `flash`:

```html
{{#if flash.success}}<div class="flash success">{{flash.success}}</div>{{/if}}
{{#if flash.error}}<div class="flash error">{{flash.error}}</div>{{/if}}
```

Dopo il rendering i flash sono già stati rimossi dalla sessione.

## Cookie e sicurezza

Il cookie di sessione è `HttpOnly` e `SameSite=Lax`, quindi non è leggibile da
JavaScript. Non c'è ancora una cifratura lato applicazione: non mettere nelle
sessioni dati sensibili se il server non è sotto il tuo controllo.

## Limiti

- Le sessioni sono in memoria: si perdono al riavvio e non sono condivise tra
  più processi.
- Non c'è `invalidate()` esposta: puoi rimuovere gli attributi con
  `session.remove(...)`; per distruggere la sessione serve accedere al
  `SessionManager` (uso interno, vedi [Estendere](estendere.md)).
- Attenzione a memorizzare oggetti grandi o non serializzabili per lunghe
  permanenze.

Vedi anche: [Richiesta e risposta](request-response.md),
[Modello e viste](modello-e-viste.md), [La demo TaskFlow](esempio-demo.md).
