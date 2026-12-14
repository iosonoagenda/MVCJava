# Struttura del progetto

[← Installazione](installazione.md) · [Indice](index.md) · [Primo progetto →](primo-progetto.md)

```text
MVCJava/
├── src/
│   ├── mvc/                  il framework
│   │   ├── annotations/      @Controller, @GetMapping, @PathParam, ...
│   │   ├── core/             Model, ModelAndView, View
│   │   ├── http/             router, richiesta/risposta, sessioni, dispatcher
│   │   ├── template/         motore di template
│   │   ├── util/             JSON e conversione parametri
│   │   ├── view/             ViewResolver e viste su file
│   │   └── MvcApplication.java   configurazione + server HTTP
│   ├── demo/                 applicazione di esempio (TaskFlow)
│   │   ├── controller/
│   │   └── model/
│   └── App.java              avvio della demo
├── views/                    template HTML della demo
│   ├── partials/             header e footer condivisi
│   ├── home/
│   ├── tasks/
│   └── errors/               pagine 404 e 500
├── public/                   file statici (CSS, immagini, JS)
│   └── css/style.css
├── docs/                     questa guida
├── test/                     test eseguibili con `make test`
├── lib/                      eventuali jar esterni (vuota)
├── bin/                      classi compilate (generata)
└── Makefile                  build, run, test, clean
```

## Che cosa contiene ogni package

| Package | Ruolo | Approfondimento |
|---|---|---|
| `mvc` | Configurazione dell'app e adapter HTTP | [Configurazione](configurazione.md) |
| `mvc.annotations` | Annotazioni per controller e parametri | [Controller](controller.md), [Parametri](parametri.md) |
| `mvc.core` | Astrazioni MVC: modello, vista, modello+vista | [Modello e viste](modello-e-viste.md) |
| `mvc.http` | Routing, richiesta/risposta, sessioni, dispatch | [Routing](routing.md), [Richiesta e risposta](request-response.md) |
| `mvc.template` | Motore di template | [Template engine](template-engine.md) |
| `mvc.view` | Risoluzione delle viste | [Modello e viste](modello-e-viste.md) |
| `mvc.util` | Serializzazione JSON e conversione parametri | [JSON](json.md), [Parametri](parametri.md) |
| `demo` | Applicazione di esempio | [La demo TaskFlow](esempio-demo.md) |

## Convenzioni

- I template stanno in `views/` e i file statici in `public/`, a meno che tu
  non cambi percorso con `.views(...)` / `.staticFiles(...)`
  ([Configurazione](configurazione.md)).
- Il nome di una vista è relativo a `views/`, con suffisso `.html`:
  `"tasks/index"` → `views/tasks/index.html`
  ([Modello e viste](modello-e-viste.md)).
- I partial stanno in `views/partials/` e si includono con `{{> nome}}`
  ([Template engine](template-engine.md)).
- `bin/` è generata: non contiene codice da modificare.

Il modo in cui questi pezzi collaborano è spiegato in
[Architettura MVC](architettura.md).
