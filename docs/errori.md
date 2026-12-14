# Errori

[← File statici](file-statici.md) · [Indice](index.md) · [Configurazione →](configurazione.md)

## Codici prodotti dal framework

| Codice | Quando |
|---|---|
| **400** | parametro obbligatorio mancante o non convertibile |
| **404** | nessuna rotta e nessun file statico per il percorso |
| **405** | il percorso esiste ma non per quel metodo HTTP (header `Allow`) |
| **500** | eccezione non gestita in controller o vista |

Per `OPTIONS` su un percorso valido il framework risponde **204** con `Allow`.

## Pagine di errore

Il `Dispatcher` cerca, in ordine:

1. `views/errors/404.html` o `views/errors/500.html` (in base allo status);
2. `views/error.html` come fallback;
3. testo semplice: `404 Pagina non trovata: /percorso` più lo stack trace se
   `debug` è attivo.

Nel modello della pagina di errore trovi:

| Attributo | Contenuto |
|---|---|
| `title` | es. `404 · Errore` |
| `status` | codice numerico |
| `message` | messaggio leggibile |
| `path` | percorso richiesto |
| `error` | l'eccezione (solo per 500) |
| `stackTrace` | stack trace testuale (solo 500 con debug) |

Esempio `views/errors/404.html`:

```html
{{> header}}
<section class="error-page">
  <p class="error-code">{{status}}</p>
  <h1>Pagina non trovata</h1>
  <p>{{message}}</p>
  <p class="muted">Percorso: {{path}}</p>
  <a class="button" href="/">Torna alla home</a>
</section>
{{> footer}}
```

## Debug

Di default `debug` è `true` e la pagina 500 mostra lo stack trace. In
produzione disattivalo:

```java
MvcApplication.create(8080)
    .debug(false)
    .start();
```

([Configurazione](configurazione.md)).

## Errori lanciati dai controller

```java
@GetMapping("/boom")
public String boom() {
    throw new IllegalStateException("Esempio di errore");
}
```

Il dispatcher cattura l'eccezione e renderizza la 500. Se vuoi uno status
diverso, imposta `response.status(...)` e restituisci una vista (come fa la demo
per l'attività inesistente, [La demo TaskFlow](esempio-demo.md)).

## Errori di binding

Un parametro `int` mancante o non numerico produce 400 con un messaggio:

```text
Richiesta non valida: For input string: "abc"
```

Puoi controllare i valori nel controller prima della conversione ricevendo
`String` e convertendo a mano, se preferisci messaggi tuoi
([Parametri](parametri.md)).

Vedi anche: [Richiesta e risposta](request-response.md),
[Modello e viste](modello-e-viste.md).
