package mvc.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Associa un metodo del controller a una richiesta HTTP DELETE. */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface DeleteMapping {
    /** Percorso della rotta, ad esempio {@code "/tasks/{id}"}. */
    String value() default "/";
}
