# FAQ

[← Riferimento API](riferimento-api.md) · [Indice](index.md)

### Serve Maven o Gradle?

No. Il progetto compila con `javac` e non ha dipendenze. Puoi comunque usare un build tool se preferisci: il codice è Java standard.

### Quale versione di Java serve?

JDK 17 o superiore. Il `Makefile` compila con `--release 17` per compatibilità; è stato testato con JDK 25/27.

### Dove metto i template?

In `views/` per convenzione, con nome vista relativo: `"tasks/index"` → `views/tasks/index.html`. Puoi cambiare cartella con `.views(Path.of(...))` ([Configurazione](configurazione.md)).

### Dove metto CSS e immagini?

In `public/` per convenzione (`/css/style.css`). Configurabile con `.staticFiles(...)` ([File statici](file-statici.md)).

### Come cambio porta?

`MvcApplication.create(8081)` oppure `.port(8081)`. La demo accetta `--port 8081` ([Configurazione](configurazione.md)).

### Il server non si ferma / il main termina subito?

`start()` non blocca: il processo resta vivo finché il server ha thread attivi. Chiama `stop()` per fermarlo, oppure `Ctrl+C`. Nei test si usa `app.stop()`.

### Posso gestire upload di file?

Non con il binding standard: i form multipart non sono interpretati. Puoi leggere il corpo grezzo con `@Body byte[]` e parsarlo tu ([Parametri](parametri.md)).

### Posso ricevere JSON nel body come oggetto?

Non è incluso un parser JSON: `@Body String body` ti dà il testo. Usa una libreria esterna (jar in `lib/`) o un parser tuo ([JSON](json.md)).

### Come collego un database?

Metti JDBC nel tuo repository/servizio (come `TaskRepository` della demo, che però è in memoria) e passalo ai controller. Il framework non impone nulla ([La demo TaskFlow](esempio-demo.md)).

### Perché la pagina 500 mostra lo stack trace?

Perché `debug` è `true` di default. Usa `.debug(false)` in produzione ([Errori](errori.md)).

### Le sessioni sopravvivono al riavvio?

No: sono in memoria. Si perdono anche dopo 30 minuti di inattività ([Sessioni e flash](sessioni-e-flash.md)).

### Perché ricevo 405 invece di 404?

Il percorso esiste ma con un altro metodo HTTP. Controlla l'header `Allow` ([Routing](routing.md)).

### Perché il parametro `int` mi dà 400?

Manca o non è un numero valido. Il messaggio spiega il problema ([Parametri](parametri.md)).

### Posso usare più istanze del server nello stesso programma?

Sì, su porte diverse (o `0` per una porta libera). È quello che fanno i test ([Configurazione](configurazione.md)).

### Le modifiche ai template richiedono un riavvio?

No: i template sono riletti dal disco a ogni richiesta. Le modifiche ai file `.java` invece richiedono ricompilazione.

### Come estendo il framework?

Vedi [Estendere](estendere.md): viste e resolver personalizzati, handler diretti, binding custom.

### Dove trovo esempi completi?

In `src/demo` e `views/`, spiegati in [La demo TaskFlow](esempio-demo.md). Il percorso "primo progetto" è in [Primo progetto](primo-progetto.md).
