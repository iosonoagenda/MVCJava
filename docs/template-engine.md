# Template engine

[← Modello e viste](modello-e-viste.md) · [Indice](index.md) · [Richiesta e risposta →](request-response.md)

`mvc.template.TemplateEngine` è un piccolo motore ispirato a
Mustache/Handlebars: nessun codice Java nei template, solo espressioni e
blocchi. I template sono file HTML in `views/`, renderizzati da
`TemplateView` ([Modello e viste](modello-e-viste.md)).

## Variabili

```html
<h1>{{title}}</h1>          <!-- con escape HTML -->
<div>{{{htmlGrezzo}}}</div> <!-- senza escape -->
```

- `{{...}}` fa escape di `& < > " '`: sicuro per contenuti utente.
- `{{{...}}}` scrive il valore così com'è: usalo solo con contenuti fidati.

Se il valore è `null` viene stampato stringa vuota.

## Percorsi di proprietà

```html
{{user.name}}
{{user.address.city}}
{{tasks.0.title}}      <!-- indice di una lista -->
{{tasks.length}}       <!-- dimensione di lista, mappa, array o stringa -->
{{this.title}}         <!-- dentro un each -->
{{@index}}             <!-- variabili di ciclo -->
```

Come si risolve una proprietà su un oggetto:

1. chiave di una `Map` (anche chiavi non stringa confrontate con `toString`);
2. `length`/`size` per collezioni, mappe, array e stringhe;
3. indice numerico per `List` e array;
4. metodo getter `getX()` o `isX()`;
5. metodo `x()` (stile record);
6. campo pubblico `x`;
7. `Optional` viene sgomberato automaticamente.

## if / else / unless

```html
{{#if task.done}}
  <span class="badge done">Completata</span>
{{else}}
  <span class="badge">Da fare</span>
{{/if}}

{{#unless tasks.length}}
  <p>Nessuna attività.</p>
{{/unless}}
```

Sono considerati falsi: `null`, `false`, stringa vuota, collezione o mappa
vuota, array vuoto, `Optional` vuoto. Tutto il resto è vero (incluso `0`).

## each

```html
<ul>
{{#each tasks}}
  <li class="{{#if this.done}}done{{/if}}">
    {{@index}}. {{this.title}} ({{this.createdAtLabel}})
  </li>
{{else}}
  <li>Nessuna attività.</li>
{{/each}}
</ul>
```

Variabili disponibili nel ciclo:

| Variabile | Significato |
|---|---|
| `this` | elemento corrente |
| `@index` | indice (0-based) |
| `@first`, `@last` | booleani |
| `@key` | chiave, se stai iterando una `Map` |

`each` funziona con `Iterable`, `Map` (itera i valori con `@key`), array e
anche valori singoli (li renderizza una volta). Il blocco `{{else}}` viene
mostrato quando non c'è nulla da iterare.

## Partial

```html
{{> header}}
 ...contenuto...
{{> footer}}
```

I partial sono file dentro `views/partials/` (o relativi alla radice delle
viste), inclusi ricorsivamente. Un partial può includerne altri; c'è un limite
di annidamento (20) per evitare cicli infiniti.

## Commenti

```html
{{! questo non viene mostrato }}
```

## Esempio completo

`views/tasks/index.html`:

```html
{{> header}}
<h1>{{title}}</h1>

{{#if tasks.length}}
  <table>
  {{#each tasks}}
    <tr>
      <td>{{this.id}}</td>
      <td>{{this.title}}</td>
      <td>{{#if this.done}}fatto{{else}}da fare{{/if}}</td>
    </tr>
  {{/each}}
  </table>
{{else}}
  <p>Nessuna attività.</p>
{{/if}}

{{> footer}}
```

## Limitazioni

- Le espressioni sono solo percorsi (`a.b.c`): niente operatori, confronti o
  chiamate con argomenti. Per logica più complessa prepara i dati nel
  controller.
- Non esiste `else if`; annida un altro `{{#if}}` dentro `{{else}}`.
- I template non sono in cache: ogni richiesta rilegge i file dal disco (comodo
  in sviluppo).
- L'escape è fisso (HTML) e disattivabile solo con `{{{...}}}`.
- Un errore di sintassi o di rendering lancia `TemplateException` e produce una
  pagina 500 ([Errori](errori.md)).

Vedi anche: [Modello e viste](modello-e-viste.md),
[La demo TaskFlow](esempio-demo.md), [Riferimento API](riferimento-api.md).
