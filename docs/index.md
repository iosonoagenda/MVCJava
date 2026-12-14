# Guida al framework MVC Java

Benvenuto! Questa guida accompagna il framework MVC che vive in `src/mvc`: un
piccolo framework web in Java puro, **senza dipendenze esterne**, costruito
sopra il server HTTP del JDK. Insieme al framework trovi una demo completa
(TaskFlow) che puoi usare come punto di partenza.

Ogni documento affronta un argomento e linka quelli collegati: puoi leggerla
in ordine oppure saltare direttamente a ciò che ti serve.

## Se vuoi…

| Obiettivo | Parti da |
|---|---|
| Compilare ed eseguire il progetto | [Installazione](installazione.md) |
| Capire com'è organizzato il codice | [Struttura del progetto](struttura-progetto.md) |
| Scrivere la tua prima pagina | [Primo progetto](primo-progetto.md) |
| Capire il flusso di una richiesta | [Architettura MVC](architettura.md) |
| Aggiungere una pagina o una API | [Routing](routing.md) e [Controller](controller.md) |
| Usare parametri, form e query string | [Parametri](parametri.md) |
| Passare dati ai template | [Modello e viste](modello-e-viste.md) |
| Scrivere template HTML | [Template engine](template-engine.md) |
| Leggere richiesta e risposta HTTP | [Richiesta e risposta](request-response.md) |
| Usare sessioni e messaggi flash | [Sessioni e flash](sessioni-e-flash.md) |
| Restituire JSON | [JSON](json.md) |
| Servire CSS, immagini, JavaScript | [File statici](file-statici.md) |
| Gestire gli errori | [Errori](errori.md) |
| Configurare l'applicazione | [Configurazione](configurazione.md) |
| Estendere il framework | [Estendere](estendere.md) |
| Vedere la demo in azione | [La demo TaskFlow](esempio-demo.md) |
| Cercare una classe o un metodo | [Riferimento API](riferimento-api.md) |
| Risolvere un dubbio | [FAQ](faq.md) |

## Percorsi consigliati

- **Voglio solo usarlo**: [Installazione](installazione.md) → [Primo progetto](primo-progetto.md) → [Routing](routing.md) → [Controller](controller.md) → [Template engine](template-engine.md).
- **Voglio capire come funziona**: [Architettura MVC](architettura.md) → [Richiesta e risposta](request-response.md) → [Modello e viste](modello-e-viste.md) → [Riferimento API](riferimento-api.md).
- **Voglio estenderlo o modificarlo**: [Architettura MVC](architettura.md) → [Estendere](estendere.md) → [Riferimento API](riferimento-api.md).

## Un assaggio

```java
@Controller
public class HomeController {

    @GetMapping("/")
    public String index(Model model) {
        model.add("title", "Home");
        return "home/index";   // renderizza views/home/index.html
    }
}
```

```java
MvcApplication.create(8080)
    .controllers(new HomeController())
    .start();
```

Il resto lo trovi nelle pagine collegate qui sopra. Buona lettura!
