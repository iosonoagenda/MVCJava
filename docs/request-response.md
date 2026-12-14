# Richiesta e risposta

[← Template engine](template-engine.md) · [Indice](index.md) · [Sessioni e flash →](sessioni-e-flash.md)

I controller possono ricevere `Request` e `Response` e usarli direttamente.
Sono in `mvc.http`.

## Request

| Metodo | Restituisce |
|---|---|
| `method()` | `HttpMethod` (GET, POST, …) |
| `path()` | percorso decodificato |
| `header(name)` / `headers(name)` | header (case-insensitive) |
| `contentType()` | valore di `Content-Type` |
| `query(name)` / `query(name, default)` | primo parametro della query |
| `queryAll(name)` | tutti i valori di un parametro |
| `queryParams()` | mappa completa |
| `form(name)` / `form()` | campi di un form urlencoded |
| `param(name)` | cerca in percorso, query, form |
| `pathParam(name)` / `pathParams()` | variabili del percorso |
| `body()` | corpo come stringa UTF-8 |
| `bodyBytes()` | corpo come `byte[]` |
| `cookie(name)` / `cookies()` | cookie |
| `session()` / `sessionOrNull()` | sessione (vedi sotto) |
| `flash(key, value)` / `consumeFlash()` | messaggi flash |

```java
@GetMapping("/debug")
public String debug(Request request, Model model) {
    model.add("path", request.path());
    model.add("userAgent", request.header("User-Agent"));
    model.add("q", request.query("q", ""));
    return "debug";
}
```

## Response

| Metodo | Effetto |
|---|---|
| `status(code)` | imposta lo status |
| `header(name, value)` | aggiunge un header |
| `contentType(value)` | imposta (sostituisce) il Content-Type |
| `body(bytes)` | imposta il corpo |
| `send(text)` | corpo UTF-8 |
| `html(html)` | corpo HTML + Content-Type |
| `text(text)` | testo semplice |
| `json(json)` | JSON |
| `redirect(location)` | 302 + `Location` |
| `cookie(name, value)` | cookie (`HttpOnly`, `SameSite=Lax`, `Path=/`) |
| `cookie(name, value, maxAge)` | cookie con scadenza |

```java
@GetMapping("/status")
public void status(Response response) {
    response.status(201)
            .header("X-Demo", "sì")
            .json("{\"ok\":true}");
}
```

Se scrivi un corpo senza impostare il Content-Type, il server usa
`text/plain; charset=utf-8`.

## Scrivere la risposta o restituire una vista?

Entrambi sono validi:

- **Restituisci un valore** quando vuoi che il framework gestisca vista o JSON
  ([Controller](controller.md)).
- **Usa `Response`** quando ti servono status particolari, header, cookie o
  contenuti grezzi. Un metodo `void` che ha già scritto la risposta va bene.

## Corpo e codifica

Il corpo è sempre gestito come byte; `body()` e `send()` usano UTF-8. Per
contenuti binari usa `body(byte[])` / `bodyBytes()`.

## Cookie

```java
response.cookie("tema", "scuro", 60 * 60 * 24 * 30);
```

Il valore viene codificato URL; `request.cookie("tema")` lo decodifica.
I cookie di sessione sono gestiti automaticamente
([Sessioni e flash](sessioni-e-flash.md)).

Vedi anche: [Parametri](parametri.md), [Errori](errori.md),
[Riferimento API](riferimento-api.md).
