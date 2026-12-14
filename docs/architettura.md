# Architettura MVC

[← Primo progetto](primo-progetto.md) · [Indice](index.md) · [Routing →](routing.md)

Il framework segue il classico pattern **Model–View–Controller**:

| Ruolo | Che cosa fa | Classi del framework |
|---|---|---|
| **Model** | Contiene dati e regole dell'applicazione | `mvc.core.Model`, i tuoi oggetti di dominio |
| **View** | Trasforma il modello in una risposta (HTML, JSON, CSV…) | `mvc.core.View`, `mvc.view.TemplateView`, `mvc.template.TemplateEngine` |
| **Controller** | Riceve la richiesta, decide cosa fare, prepara il modello | classi annotate con `@Controller`, `mvc.http.ControllerMethod` |
| **Dispatcher** | Collega le parti: matching della rotta e invocazione | `mvc.http.Dispatcher`, `mvc.http.Router`, `mvc.MvcApplication` |

## Il viaggio di una richiesta

```text
Browser
  │  HTTP
  ▼
MvcApplication (com.sun.net.httpserver)
  │  costruisce Request e Response
  ▼
Dispatcher ──► Router ──► Route ──► ControllerMethod
  │                                      │
  │                                      ▼
  │                                 Controller
  │                                      │  popola Model
  │                                      ▼
  └──────────────► ViewResolver ──► TemplateView ──► TemplateEngine
                                         │
                                         ▼
                                      Response
                                         │
                                         ▼
                                      Browser
```

Passo per passo:

1. **Server HTTP**: `MvcApplication` riceve la richiesta e la adatta a
   `Request`/`Response` ([Richiesta e risposta](request-response.md)).
2. **Matching**: `Router` confronta metodo e percorso con le rotte registrate
   ([Routing](routing.md)). Se nessuna rotta corrisponde si prova con i file
   statici ([File statici](file-statici.md)); altrimenti 404 o 405
   ([Errori](errori.md)).
3. **Binding**: `ControllerMethod` converte i parametri della richiesta negli
   argomenti del metodo controller ([Parametri](parametri.md)).
4. **Controller**: il tuo metodo applica la logica, chiama repository/servizi
   e popola il `Model`.
5. **Interpretazione del risultato**: una `String` è il nome di una vista, un
   `Map`/POJO diventa JSON, `"redirect:..."` è un redirect, ecc.
   ([Controller](controller.md)).
6. **Vista**: `ViewResolver` trova il template e `TemplateEngine` lo renderizza
   ([Modello e viste](modello-e-viste.md), [Template engine](template-engine.md)).
7. **Risposta**: `Response` viene inviata al browser.

## Concorrenza

- Il server usa un pool di thread: richieste diverse possono essere gestite
  in parallelo.
- Le sessioni sono salvate in `ConcurrentHashMap`
  ([Sessioni e flash](sessioni-e-flash.md)).
- I template vengono letti dal disco a ogni richiesta: nessuno stato condiviso
  mutabile.
- Nella demo il repository delle attività è thread-safe
  ([La demo TaskFlow](esempio-demo.md)).

Il framework non contiene un container di dependency injection: i controller
si creano a mano e si passano a `.controllers(...)`. Puoi fare constructor
injection come nella demo.

## Scelte di design

- **Zero dipendenze**: solo JDK (`jdk.httpserver` incluso).
- **Convenzione prima della configurazione**: `views/`, `public/`, nome vista →
  file `.html`.
- **Piccolo e leggibile**: ogni classe ha una responsabilità e la guida
  rimanda al file che la spiega.
- **Estendibile**: puoi implementare `View`, `ViewResolver` o registrare
  `Handler` diretti ([Estendere](estendere.md)).

La mappa delle classi è in [Riferimento API](riferimento-api.md).
