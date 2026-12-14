package mvc.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca una classe come controller: i suoi metodi pubblici annotati con
 * {@link GetMapping}, {@link PostMapping}, {@link PutMapping},
 * {@link PatchMapping} o {@link DeleteMapping} vengono registrati nel router.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Controller {
}
