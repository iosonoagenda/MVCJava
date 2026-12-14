package mvc.http;

import mvc.annotations.Body;
import mvc.annotations.FormParam;
import mvc.annotations.PathParam;
import mvc.annotations.QueryParam;
import mvc.core.Model;
import mvc.core.ModelAndView;
import mvc.core.View;
import mvc.util.Converter;
import mvc.util.Json;
import mvc.view.ViewResolver;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Map;

/**
 * Adatta un metodo di un controller a un {@link Handler}: converte i
 * parametri della richiesta negli argomenti del metodo e interpreta il
 * valore restituito (nome di vista, redirect, JSON, ...).
 */
public final class ControllerMethod implements Handler {

    private final Object controller;
    private final Method method;
    private final ViewResolver viewResolver;

    public ControllerMethod(Object controller, Method method, ViewResolver viewResolver) {
        this.controller = controller;
        this.method = method;
        this.viewResolver = viewResolver;
    }

    public Object controller() {
        return controller;
    }

    public Method method() {
        return method;
    }

    @Override
    public void handle(Request request, Response response) throws Exception {
        Model model = new Model();
        Map<String, Object> flash = request.consumeFlash();
        if (!flash.isEmpty()) {
            model.add("flash", flash);
        }

        Object[] arguments;
        try {
            arguments = resolveArguments(request, response, model);
        } catch (IllegalArgumentException e) {
            response.status(400).text("Richiesta non valida: " + e.getMessage());
            return;
        }

        Object result;
        try {
            result = method.invoke(controller, arguments);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Exception exception) {
                throw exception;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw e;
        }
        applyResult(result, request, response, model);
    }

    private Object[] resolveArguments(Request request, Response response, Model model) {
        Parameter[] parameters = method.getParameters();
        Object[] values = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            Class<?> type = parameter.getType();
            if (type == Request.class) {
                values[i] = request;
            } else if (type == Response.class) {
                values[i] = response;
            } else if (type == Model.class) {
                values[i] = model;
            } else if (parameter.isAnnotationPresent(PathParam.class)) {
                String name = parameter.getAnnotation(PathParam.class).value();
                values[i] = Converter.convert(request.pathParam(name), type);
            } else if (parameter.isAnnotationPresent(QueryParam.class)) {
                String name = parameter.getAnnotation(QueryParam.class).value();
                values[i] = Converter.convert(request.query(name), type);
            } else if (parameter.isAnnotationPresent(FormParam.class)) {
                String name = parameter.getAnnotation(FormParam.class).value();
                values[i] = Converter.convert(request.form(name), type);
            } else if (parameter.isAnnotationPresent(Body.class)) {
                if (type == String.class) {
                    values[i] = request.body();
                } else if (type == byte[].class) {
                    values[i] = request.bodyBytes();
                } else {
                    throw new IllegalArgumentException("@Body supporta solo String o byte[]: " + type.getName());
                }
            } else {
                throw new IllegalArgumentException(
                        "parametro non annotato nel controller " + method.getName() + " (#" + (i + 1) + ")");
            }
        }
        return values;
    }

    private void applyResult(Object result, Request request, Response response, Model model) throws Exception {
        if (result == null) {
            return;
        }
        if (result instanceof ModelAndView modelAndView) {
            Model merged = new Model();
            merged.addAll(model.asMap());
            merged.addAll(modelAndView.model().asMap());
            render(modelAndView.viewName(), merged, request, response);
        } else if (result instanceof View view) {
            view.render(request, response, model);
        } else if (result instanceof CharSequence viewName) {
            String name = viewName.toString();
            if (name.startsWith("redirect:")) {
                response.redirect(name.substring("redirect:".length()).trim());
            } else {
                render(name, model, request, response);
            }
        } else if (result instanceof byte[] bytes) {
            response.body(bytes);
        } else {
            response.json(Json.write(result));
        }
    }

    private void render(String viewName, Model model, Request request, Response response) throws Exception {
        View view = viewResolver == null ? null : viewResolver.resolve(viewName);
        if (view == null) {
            throw new IllegalStateException("Vista non trovata: " + viewName);
        }
        view.render(request, response, model);
    }
}
