# Riferimento API

[← La demo TaskFlow](esempio-demo.md) · [Indice](index.md) · [FAQ →](faq.md)

Panoramica delle classi pubbliche, raggruppate per package. Per i dettagli
d'uso segui i link alle guide.

## `mvc`

### `MvcApplication`

Applicazione e server HTTP.

```java
static MvcApplication create()
static MvcApplication create(int port)
int port()
MvcApplication port(int port)
MvcApplication debug(boolean debug)
MvcApplication views(Path directory)
MvcApplication views(ViewResolver resolver)
MvcApplication staticFiles(Path directory)
MvcApplication controllers(Object... controllers)
MvcApplication route(HttpMethod method, String pattern, Handler handler)
MvcApplication get/post/put/patch/delete(String pattern, Handler handler)
MvcApplication start() throws IOException
void stop()
```

Guida: [Configurazione](configurazione.md).

## `mvc.annotations`

| Annotazione | Target | Uso |
|---|---|---|
| `@Controller` | classe | marca un controller |
| `@GetMapping("/p")` | metodo | rotta GET |
| `@PostMapping("/p")` | metodo | rotta POST |
| `@PutMapping("/p")` | metodo | rotta PUT |
| `@PatchMapping("/p")` | metodo | rotta PATCH |
| `@DeleteMapping("/p")` | metodo | rotta DELETE |
| `@PathParam("id")` | parametro | variabile di percorso |
| `@QueryParam("q")` | parametro | query string |
| `@FormParam("title")` | parametro | campo form |
| `@Body` | parametro | corpo grezzo (`String` o `byte[]`) |

Guide: [Controller](controller.md), [Parametri](parametri.md).

## `mvc.core`

| Classe | Descrizione |
|---|---|
| `Model` | mappa ordinata di attributi: `add`, `addAll`, `get`, `contains`, `asMap`, `size`, `isEmpty` |
| `View` | interfaccia `render(Request, Response, Model)` |
| `ModelAndView` | coppia nome vista + modello |

Guida: [Modello e viste](modello-e-viste.md).

## `mvc.http`

| Classe | Descrizione |
|---|---|
| `HttpMethod` | enum GET, POST, PUT, PATCH, DELETE, HEAD, OPTIONS |
| `Handler` | interfaccia funzionale `handle(Request, Response)` |
| `PathPattern` | percorso con variabili `{nome}`; `of`, `match`, `literalSegments` |
| `Route` | metodo + pattern + handler |
| `Router` | registro rotte; `get/post/put/patch/delete/route`, `match`, `routes` |
| `Router.MatchResult` | esito: `found`, `route`, `pathParams`, `methodNotAllowed`, `allowedMethods`, `allowHeader` |
| `Request` | richiesta HTTP: header, query, form, path param, body, cookie, sessione |
| `Response` | risposta: status, header, body, html/text/json, redirect, cookie |
| `Session` | attributi di sessione e flash |
| `SessionManager` | sessioni in memoria con scadenza |
| `StaticFiles` | servizio dei file statici |
| `ControllerMethod` | adatta un metodo controller a `Handler` |
| `Dispatcher` | matching, invocazione, statici ed errori |

Guide: [Routing](routing.md), [Richiesta e risposta](request-response.md),
[Sessioni e flash](sessioni-e-flash.md), [File statici](file-statici.md),
[Errori](errori.md).

## `mvc.template`

| Classe | Descrizione |
|---|---|
| `TemplateEngine` | `render(String template, Model model)` e `render(template, model, partialResolver)` |
| `TemplateException` | errore di sintassi/rendering |

Guida: [Template engine](template-engine.md).

## `mvc.view`

| Classe | Descrizione |
|---|---|
| `ViewResolver` | interfaccia funzionale `View resolve(String name)` |
| `TemplateView` | vista su file di template |
| `TemplateViewResolver` | risolve `nome` → `views/nome.html`, partial in `views/partials/` |

Guida: [Modello e viste](modello-e-viste.md).

## `mvc.util`

| Classe | Descrizione |
|---|---|
| `Json` | `write(Object)` → stringa JSON |
| `Converter` | `convert(String value, Class<?> target)` |

Guide: [JSON](json.md), [Parametri](parametri.md).

## `demo`

Applicazione di esempio: `demo.DemoApplication`,
`demo.controller.*`, `demo.model.*`. Guida:
[La demo TaskFlow](esempio-demo.md).

## Note

Alcuni metodi pubblici sono pensati per l'adapter HTTP interno (ad esempio il
costruttore di `Request` o `Request.setPathParams`): sono documentati perché
il framework è aperto, ma normalmente non li chiami dalle tue applicazioni.
