# File statici

[← JSON](json.md) · [Indice](index.md) · [Errori →](errori.md)

Il framework serve automaticamente i file presenti in `public/` (o nella
cartella configurata) quando nessuna rotta dinamica corrisponde.

```text
public/
├── css/style.css
├── js/app.js
└── img/logo.png
```

```html
<link rel="stylesheet" href="/css/style.css">
<img src="/img/logo.png" alt="logo">
```

## Configurazione

Il percorso predefinito è `public/`; puoi cambiarlo:

```java
MvcApplication.create(8080)
    .staticFiles(Path.of("assets"))
    .start();
```

Vedi [Configurazione](configurazione.md).

## Ordine di risoluzione

1. rotta dinamica (controller o `Handler` registrato);
2. file statico;
3. errore 404 ([Errori](errori.md)).

Questo significa che una rotta `/css/style.css` registrata a mano vince sul
file statico con lo stesso nome.

## Comportamento

- Solo `GET` e `HEAD`: gli altri metodi non servono file.
- `/` viene mappato a `index.html` se esiste.
- Una cartella viene mappata al suo `index.html`.
- Il percorso è normalizzato: `../` e percorsi assoluti non possono uscire
  dalla cartella configurata (protezione da path traversal).
- Il `Content-Type` è dedotto dall'estensione:

| Estensione | Content-Type |
|---|---|
| `.html`, `.htm` | `text/html; charset=utf-8` |
| `.css` | `text/css; charset=utf-8` |
| `.js`, `.mjs` | `text/javascript; charset=utf-8` |
| `.json` | `application/json; charset=utf-8` |
| `.svg` | `image/svg+xml` |
| `.png`, `.jpg`, `.gif`, `.webp`, `.ico` | immagini |
| `.woff`, `.woff2`, `.ttf` | font |
| `.pdf`, `.mp4`, `.webm`, `.mp3` | documenti/media |
| altro | `application/octet-stream` |

Non ci sono header di cache: ogni richiesta rilegge il file dal disco.

Vedi anche: [Routing](routing.md), [Configurazione](configurazione.md),
[La demo TaskFlow](esempio-demo.md).
