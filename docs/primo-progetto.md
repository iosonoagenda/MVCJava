# Primo progetto

[← Struttura del progetto](struttura-progetto.md) · [Indice](index.md) · [Architettura MVC →](architettura.md)

Creiamo una mini applicazione "Ciao" con un controller, una vista HTML e una
seconda rotta che restituisce JSON.

## 1. Il controller

Crea `src/hello/HelloController.java`:

```java
package hello;

import mvc.annotations.Controller;
import mvc.annotations.GetMapping;
import mvc.core.Model;

@Controller
public class HelloController {

    @GetMapping("/hello")
    public String hello(Model model) {
        model.add("name", "Mondo");
        return "hello";            // → views/hello.html
    }
}
```

`@Controller` marca la classe, `@GetMapping` collega il metodo a una rotta,
`Model` trasporta i dati alla vista. Approfondisci in
[Controller](controller.md) e [Routing](routing.md).

## 2. La vista

Crea `views/hello.html`:

```html
<!doctype html>
<html lang="it">
<head>
  <meta charset="utf-8">
  <title>Ciao</title>
</head>
<body>
  <h1>Ciao {{name}}!</h1>
</body>
</html>
```

`{{name}}` legge l'attributo `name` dal modello. La sintassi completa è in
[Template engine](template-engine.md).

## 3. L'avvio

Crea `src/hello/HelloApp.java`:

```java
package hello;

import mvc.MvcApplication;

public class HelloApp {
    public static void main(String[] args) throws Exception {
        MvcApplication.create(8080)
                .controllers(new HelloController())
                .start();
    }
}
```

`views/` e `public/` sono i percorsi predefiniti, quindi non serve configurarli.
Se vuoi cambiarli: [Configurazione](configurazione.md).

## 4. Esegui

```bash
make build
java -cp bin hello.HelloApp
```

Apri <http://localhost:8080/hello>.

> Se la demo principale è già in esecuzione sulla 8080, usa `create(8081)` o
> ferma prima l'altra applicazione.

## 5. Aggiungi una API JSON

Nello stesso controller puoi restituire un oggetto invece di un nome di vista:
il framework lo serializza automaticamente in JSON
([JSON](json.md)).

```java
import java.util.Map;
import mvc.annotations.GetMapping;

@GetMapping("/api/hello")
public Map<String, Object> helloJson() {
    return Map.of("message", "Ciao dal MVC", "ok", true);
}
```

Apri <http://localhost:8080/api/hello>: ricevi
`{"ok":true,"message":"Ciao dal MVC"}` senza scrivere una vista.

## Dove andare ora

- Capire il flusso completo: [Architettura MVC](architettura.md)
- Gestire form e parametri: [Parametri](parametri.md)
- Sessioni e messaggi flash: [Sessioni e flash](sessioni-e-flash.md)
