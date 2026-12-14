package mvc.view;

import mvc.core.View;

/**
 * Risolve il nome logico di una vista (ad esempio {@code "tasks/index"})
 * in una {@link View} concreta.
 */
@FunctionalInterface
public interface ViewResolver {

    /**
     * @return la vista, oppure {@code null} se il nome non esiste
     */
    View resolve(String name);
}
