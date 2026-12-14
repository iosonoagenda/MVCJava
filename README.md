# MVC Java

Un piccolo framework **MVC** per Java, senza dipendenze esterne, costruito
sopra il server HTTP del JDK. Include una demo completa (TaskFlow) e una guida
in italiano divisa per argomento.

## Caratteristiche

- Server HTTP integrato (`com.sun.net.httpserver`) con pool di thread
- Routing con parametri di percorso (`/tasks/{id}`), 404/405/OPTIONS corretti
- Controller annotati (`@Controller`, `@GetMapping`, `@PostMapping`, …)
- Binding automatico di path/query/form/body con conversione dei tipi
- Template engine HTML (variabili, `if`, `each`, partial, escape)
- Modello e viste (`Model`, `ModelAndView`, `View`, `ViewResolver`)
- Risposte JSON automatiche per `Map`, `List`, record e POJO
- File statici, sessioni, messaggi flash, pagine di errore personalizzabili
- Zero dipendenze: basta un JDK 17+

## Avvio rapido

```bash
make run
```

Apri:

- <http://localhost:8080> – home della demo
- <http://localhost:8080/tasks> – gestione attività
- <http://localhost:8080/api/tasks> – API JSON

Altre porta: `java -cp bin App --port 8081`.

## Test

```bash
make test
```

## Struttura

```text
src/mvc/      il framework
src/demo/     l'applicazione demo
views/        template HTML
public/       file statici (CSS, immagini, JS)
docs/         la guida in italiano
test/         test senza JUnit
```

Dettagli in [docs/struttura-progetto.md](docs/struttura-progetto.md).

## Documentazione

La guida completa parte da **[docs/index.md](docs/index.md)**. Alcune pagine:

- [Installazione](docs/installazione.md)
- [Primo progetto](docs/primo-progetto.md)
- [Architettura MVC](docs/architettura.md)
- [Routing](docs/routing.md) · [Controller](docs/controller.md) · [Parametri](docs/parametri.md)
- [Modello e viste](docs/modello-e-viste.md) · [Template engine](docs/template-engine.md)
- [Richiesta e risposta](docs/request-response.md) · [Sessioni e flash](docs/sessioni-e-flash.md)
- [JSON](docs/json.md) · [File statici](docs/file-statici.md) · [Errori](docs/errori.md)
- [Configurazione](docs/configurazione.md) · [Estendere](docs/estendere.md)
- [La demo TaskFlow](docs/esempio-demo.md) · [Riferimento API](docs/riferimento-api.md) · [FAQ](docs/faq.md)

## VS Code

Il progetto è configurato per VS Code: `src` come cartella sorgente, `bin` come
output, `lib/**/*.jar` come librerie. Con l'estensione Java puoi eseguire
`src/App.java` direttamente.
