# Configurazione

[← Errori](errori.md) · [Indice](index.md) · [Estendere →](estendere.md)

`mvc.MvcApplication` è il punto di configurazione dell'applicazione. Si crea
con un factory method e si configura con una catena di metodi.

```java
MvcApplication.create(8080)
    .debug(true)
    .views(Path.of("views"))
    .staticFiles(Path.of("public"))
    .controllers(new HomeController(), new TaskController(repository))
    .get("/health", (request, response) -> response.json("{\"status\":\"ok\"}"))
    .start();
```

## Metodi

| Metodo | Descrizione |
|---|---|
| `create()` / `create(port)` | crea l'applicazione (porta default 8080) |
| `port(port)` | cambia porta prima dell'avvio (usa `0` per una porta libera) |
| `port()` | porta configurata o reale dopo l'avvio |
| `debug(boolean)` | stack trace nelle pagine 500 (default `true`) |
| `views(Path)` | template da una cartella (default `views`) |
| `views(ViewResolver)` | resolver personalizzato |
| `staticFiles(Path)` | file statici (default `public`) |
| `controllers(Object...)` | registra i controller (prima di `start`) |
| `route(method, path, handler)` | rotta generica |
| `get/post/put/patch/delete(path, handler)` | rotta per metodo |
| `start()` | avvia il server e restituisce l'app |
| `stop()` | ferma server e pool di thread |

## Valori predefiniti

| Impostazione | Default |
|---|---|
| Porta | `8080` |
| Template | `views/` con suffisso `.html` |
| File statici | `public/` |
| Debug | `true` |
| Timeout sessione | 30 minuti |
| Thread | pool di thread del JDK |

`start()` non blocca: il processo resta vivo finché il server è attivo.
Chiama `stop()` per fermarlo oppure interrompi con `Ctrl+C`.

## Porta da riga di comando

La demo lo fa già:

```java
int port = 8080;
for (int i = 0; i < args.length - 1; i++) {
    if (args[i].equals("--port")) {
        port = Integer.parseInt(args[i + 1]);
    }
}
MvcApplication.create(port).start();
```

```bash
java -cp bin App --port 8081
```

## Più istanze

Puoi avviare più `MvcApplication` nello stesso processo su porte diverse (utile
nei test):

```java
MvcApplication api = MvcApplication.create(0).start();   // porta libera
MvcApplication web = MvcApplication.create(0).start();
System.out.println(api.port() + " e " + web.port());
...
api.stop();
web.stop();
```

## Non c'è un file di configurazione

Le impostazioni sono nel codice, in stile "convenzione prima della
configurazione". Se ti serve leggere proprietà da un file, puoi farlo nel tuo
`main` e passarle alla catena di metodi.

Vedi anche: [Riferimento API](riferimento-api.md),
[Installazione](installazione.md), [Errori](errori.md).
