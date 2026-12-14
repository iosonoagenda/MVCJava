# Parametri

[← Controller](controller.md) · [Indice](index.md) · [Modello e viste →](modello-e-viste.md)

I parametri HTTP arrivano come stringhe: il framework li converte nel tipo
dichiarato dal metodo controller. La conversione è in `mvc.util.Converter`.

## Annotazioni

| Annotazione | Fonte | Esempio |
|---|---|---|
| `@PathParam("id")` | variabile del percorso | `/tasks/{id}` |
| `@QueryParam("q")` | query string | `/tasks?q=java` |
| `@FormParam("title")` | form `application/x-www-form-urlencoded` | campo `title` |
| `@Body` | corpo grezzo | `String` o `byte[]` |

```java
@GetMapping("/tasks/{id}")
public String show(@PathParam("id") int id, @QueryParam("tab") String tab) {
    ...
}

@PostMapping("/tasks")
public String create(@FormParam("title") String title) {
    ...
}

@PostMapping("/api/echo")
public String echo(@Body String body) {
    return body;
}
```

Puoi anche ricevere `Request`, `Response` e `Model` come descritto in
[Controller](controller.md).

## Conversioni supportate

| Tipo Java | Formato accettato |
|---|---|
| `String`, `CharSequence`, `Object` | valore così com'è |
| `int`/`Integer`, `long`, `short`, `byte` | numero intero |
| `double`, `float` | numero decimale |
| `boolean`/`Boolean` | `true`, `false`, `on`, `off`, `1`, `0`, `yes`, `no`, `si`/`sì` |
| `char`/`Character` | primo carattere |
| `UUID` | UUID standard |
| `LocalDate`, `LocalDateTime`, `LocalTime` | formato ISO (`2026-12-14`, `2026-12-14T10:30`, …) |
| `BigDecimal`, `BigInteger` | numero |
| qualsiasi `enum` | nome della costante (`DONE`, `TODO`, …) |

## Valori mancanti o invalidi

- Tipo non primitivo e parametro assente → `null`.
- Tipo primitivo (`int`, `boolean`, …) e parametro assente → **400**.
- Valore non convertibile (es. `id=abc` per un `int`) → **400**.

La pagina 400 è gestita dal dispatcher ([Errori](errori.md)).

## Form e query string

Per un form classico (`method="post"`) il browser invia
`application/x-www-form-urlencoded`; il framework popola i campi:

```html
<form method="post" action="/tasks">
  <input name="title">
  <button type="submit">Crea</button>
</form>
```

Più valori con lo stesso nome sono disponibili tramite
`request.queryAll("tag")` ([Richiesta e risposta](request-response.md)).
Tutti i campi del form sono in `request.form()`.

## Corpo della richiesta

`@Body` consegna il corpo grezzo:

```java
@PostMapping("/api/echo")
public String echo(@Body String body, Request request) {
    String type = request.contentType();   // es. application/json
    return body;
}
```

Il framework **non** fa parsing di JSON/XML nel corpo: ricevi la stringa e la
interpreti tu (o aggiungi una libreria). Vedi [JSON](json.md) e
[FAQ](faq.md).

## Limiti

- Form multipart (upload di file) non sono interpretati: solo
  `application/x-www-form-urlencoded`.
- Non ci sono valori di default dichiarativi: gestisci `null` nel controller.
- Il binding avviene solo su parametri annotati (oltre a `Request`, `Response`,
  `Model`).

Vedi anche: [Controller](controller.md), [Richiesta e risposta](request-response.md).
