# Installazione

[← Indice](index.md) · [Struttura del progetto →](struttura-progetto.md)

## Requisiti

- **JDK 17 o superiore** (il progetto è compilato con `--release 17`; è stato
  provato con JDK 25/27). Il server HTTP usa `com.sun.net.httpserver`, già
  incluso nel JDK: non serve nessuna libreria esterna.
- **Make** solo se vuoi usare i comandi rapidi del `Makefile`; puoi anche
  compilare a mano.
- **VS Code** con l'estensione Java è opzionale: il progetto è già configurato
  per usare `src` come cartella sorgente e `bin` come output.

Verifica l'ambiente:

```bash
java -version
javac -version
```

## Compilare

Con il `Makefile`:

```bash
make build
```

Oppure direttamente:

```bash
mkdir -p bin
javac --release 17 -d bin $(find src -name "*.java")
```

Le classi compilate finiscono in `bin/` (cartella generata, puoi cancellarla
quando vuoi). La struttura del codice è descritta in
[Struttura del progetto](struttura-progetto.md).

## Eseguire la demo

```bash
make run
```

equivalentemente:

```bash
java -cp bin App
```

Apri il browser su:

- <http://localhost:8080> – home della demo
- <http://localhost:8080/tasks> – gestione attività
- <http://localhost:8080/api/tasks> – API JSON

Puoi scegliere un'altra porta con `--port`:

```bash
java -cp bin App --port 8081
```

La demo è spiegata in dettaglio ne [La demo TaskFlow](esempio-demo.md).

## Eseguire i test

```bash
make test
```

I test non usano JUnit: sono un semplice `main` con controlli booleani
(`test/FrameworkTest.java`) che copre template engine, routing, JSON,
conversione dei parametri e server HTTP.

## Pulire

```bash
make clean
```

Elimina `bin/` e `bin-test/`.

## VS Code

1. Apri la cartella del progetto.
2. Assicurati di avere l'estensione **Extension Pack for Java**.
3. Apri `src/App.java` e premi *Run*.

`.vscode/settings.json` indica già `src` come sorgente e `bin` come output.

## Prossimo passo

Scrivi la tua prima pagina: [Primo progetto](primo-progetto.md).
