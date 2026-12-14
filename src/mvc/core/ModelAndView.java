package mvc.core;

/**
 * Unisce un modello e il nome della vista da renderizzare.
 *
 * <pre>{@code
 * return new ModelAndView("tasks/index", new Model().add("tasks", tasks));
 * }</pre>
 */
public final class ModelAndView {

    private final String viewName;
    private final Model model;

    public ModelAndView(String viewName) {
        this(viewName, new Model());
    }

    public ModelAndView(String viewName, Model model) {
        this.viewName = viewName;
        this.model = model == null ? new Model() : model;
    }

    public static ModelAndView of(String viewName, Model model) {
        return new ModelAndView(viewName, model);
    }

    public String viewName() {
        return viewName;
    }

    public Model model() {
        return model;
    }
}
