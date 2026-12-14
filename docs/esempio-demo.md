# La demo TaskFlow

[← Estendere](estendere.md) · [Indice](index.md) · [Riferimento API →](riferimento-api.md)

La cartella `src/demo` contiene un'applicazione completa che usa tutto il
framework: controller, viste HTML, JSON, sessioni, flash, form, file statici ed
errori.

## Avvio

```bash
make run
```

Poi apri <http://localhost:8080>.

## Rotte

| Metodo | Percorso | Descrizione |
|---|---|---|
| GET | `/` | home con conteggi |
| GET | `/tasks` | elenco attività (con `?q=` per la ricerca) |
| GET | `/tasks/new` | form nuova attività |
| POST | `/tasks` | crea (titolo obbligatorio) |
| GET | `/tasks/{id}` | dettaglio attività (404 se assente) |
| POST | `/tasks/{id}/toggle` | inverti completata/da fare |
| POST | `/tasks/{id}/delete` | elimina |
| GET | `/api/health` | stato del server in JSON |
| GET | `/api/tasks` | tutte le attività in JSON (con `?q=`) |
| GET | `/api/tasks/{id}` | una attività in JSON (404 se assente) |

Il routing è spiegato in [Routing](routing.md).

## File della demo

```text
src/demo/
├── DemoApplication.java           configurazione e avvio
├── controller/
│   ├── HomeController.java       GET /
│   ├── TaskController.java       pagine HTML e form
│   └── ApiController.java        API JSON
└── model/
    ├── Task.java                 record immutabile (id, titolo, done, data)
    └── TaskRepository.java       repository in memoria thread-safe

views/
├── partials/header.html, footer.html
├── home/index.html
├── tasks/index.html, form.html, show.html
└── errors/404.html, 500.html

public/css/style.css
```

## Il viaggio di `POST /tasks`

1. **Router**: metodo POST + percorso `/tasks` → `TaskController.create`.
2. **Binding**: `@FormParam("title") String title` legge il campo del form
   ([Parametri](parametri.md)).
3. **Controller**: valida il titolo; se manca salva un flash di errore e fa
   `redirect:/tasks/new`; altrimenti crea l'attività, salva un flash di successo
   e fa `redirect:/tasks`.
4. **Browser**: segue il redirect con `GET /tasks`.
5. **Flash**: il dispatcher sposta i messaggi nel modello; il partial
   `header.html` mostra `{{flash.success}}` o `{{flash.error}}`
   ([Sessioni e flash](sessioni-e-flash.md)).
6. **Vista**: `tasks/index.html` itera le attività con `{{#each tasks}}` e usa
   `{{this.done}}`, `{{this.createdAtLabel}}` ([Template engine](template-engine.md)).

Puoi osservare il flusso con curl:

```bash
curl -i -c cookies.txt -d "title=Prova" http://localhost:8080/tasks
curl -b cookies.txt http://localhost:8080/tasks
```

## La API JSON

`ApiController` restituisce liste, record e mappe: il framework li serializza
([JSON](json.md)).

```bash
curl http://localhost:8080/api/tasks
curl http://localhost:8080/api/tasks/1
curl http://localhost:8080/api/health
```

Esempio:

```json
{"status":"ok","time":"2026-12-14T11:25:00.123"}
```

## Esercizi suggeriti

1. Aggiungi una pagina di modifica (`GET /tasks/{id}/edit` + `POST`).
2. Aggiungi un campo `priority` al record `Task` e ordinalo nella lista.
3. Crea una vista CSV delle attività ([Estendere](estendere.md)).
4. Aggiungi un contatore di visite in sessione alla home.
5. Accetta un titolo anche via query string nella API.
6. Scrivi un test per una nuova rotta in `test/FrameworkTest.java`.

Vedi anche: [Primo progetto](primo-progetto.md),
[Modello e viste](modello-e-viste.md), [File statici](file-statici.md).
