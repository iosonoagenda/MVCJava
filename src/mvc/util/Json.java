package mvc.util;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.RecordComponent;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Serializzatore JSON minimale, senza dipendenze esterne.
 *
 * <p>Supporta {@code null}, stringhe, numeri, booleani, enum, date e tempi,
 * {@link Map}, {@link Iterable}, array, {@link java.lang.Record} e normali
 * POJO (tramite getter pubblici o campi pubblici).</p>
 */
public final class Json {

    private static final int MAX_DEPTH = 32;

    private Json() {
    }

    /** Serializza un valore in una stringa JSON. */
    public static String write(Object value) {
        StringBuilder out = new StringBuilder();
        write(value, out, new IdentityHashMap<>(), 0);
        return out.toString();
    }

    private static void write(Object value, StringBuilder out, IdentityHashMap<Object, Boolean> seen, int depth) {
        if (depth > MAX_DEPTH) {
            throw new IllegalArgumentException("Struttura troppo profonda o ciclica durante la serializzazione JSON");
        }
        if (value == null) {
            out.append("null");
            return;
        }
        if (value instanceof Optional<?> optional) {
            write(optional.orElse(null), out, seen, depth);
            return;
        }
        if (value instanceof CharSequence || value instanceof Character) {
            string(value.toString(), out);
            return;
        }
        if (value instanceof Boolean bool) {
            out.append(bool);
            return;
        }
        if (value instanceof Number number) {
            number(number, out);
            return;
        }
        if (value instanceof Enum<?> enumValue) {
            string(enumValue.name(), out);
            return;
        }
        if (value instanceof TemporalAccessor || value instanceof Date) {
            string(value.toString(), out);
            return;
        }
        if (value instanceof Map<?, ?> map) {
            if (!enter(value, seen)) {
                out.append("null");
                return;
            }
            out.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) {
                    out.append(',');
                }
                first = false;
                string(String.valueOf(entry.getKey()), out);
                out.append(':');
                write(entry.getValue(), out, seen, depth + 1);
            }
            out.append('}');
            seen.remove(value);
            return;
        }
        if (value instanceof Iterable<?> iterable) {
            if (!enter(value, seen)) {
                out.append("null");
                return;
            }
            out.append('[');
            Iterator<?> iterator = iterable.iterator();
            boolean first = true;
            while (iterator.hasNext()) {
                if (!first) {
                    out.append(',');
                }
                first = false;
                write(iterator.next(), out, seen, depth + 1);
            }
            out.append(']');
            seen.remove(value);
            return;
        }
        if (value.getClass().isArray()) {
            if (!enter(value, seen)) {
                out.append("null");
                return;
            }
            out.append('[');
            int length = Array.getLength(value);
            for (int i = 0; i < length; i++) {
                if (i > 0) {
                    out.append(',');
                }
                write(Array.get(value, i), out, seen, depth + 1);
            }
            out.append(']');
            seen.remove(value);
            return;
        }
        if (value.getClass().isRecord()) {
            writeRecord(value, out, seen, depth);
            return;
        }
        writePojo(value, out, seen, depth);
    }

    private static void writeRecord(Object value, StringBuilder out, IdentityHashMap<Object, Boolean> seen, int depth) {
        if (!enter(value, seen)) {
            out.append("null");
            return;
        }
        Class<?> type = value.getClass();
        out.append('{');
        RecordComponent[] components = type.getRecordComponents();
        for (int i = 0; i < components.length; i++) {
            RecordComponent component = components[i];
            if (i > 0) {
                out.append(',');
            }
            string(component.getName(), out);
            out.append(':');
            try {
                write(component.getAccessor().invoke(value), out, seen, depth + 1);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Impossibile leggere il componente " + component.getName(), e);
            }
        }
        out.append('}');
        seen.remove(value);
    }

    private static void writePojo(Object value, StringBuilder out, IdentityHashMap<Object, Boolean> seen, int depth) {
        Class<?> type = value.getClass();
        List<Method> getters = new ArrayList<>();
        for (Method method : type.getMethods()) {
            if (method.getDeclaringClass() == Object.class
                    || method.getParameterCount() != 0
                    || Modifier.isStatic(method.getModifiers())
                    || method.getReturnType() == void.class
                    || method.getName().equals("getClass")) {
                continue;
            }
            String name = method.getName();
            if ((name.startsWith("get") && name.length() > 3)
                    || (name.startsWith("is") && name.length() > 2
                    && (method.getReturnType() == boolean.class || method.getReturnType() == Boolean.class))) {
                getters.add(method);
            }
        }
        getters.sort(Comparator.comparing(Method::getName));

        List<Field> fields = new ArrayList<>();
        for (Field field : type.getFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                fields.add(field);
            }
        }
        fields.sort(Comparator.comparing(Field::getName));

        if (getters.isEmpty() && fields.isEmpty()) {
            string(value.toString(), out);
            return;
        }
        if (!enter(value, seen)) {
            out.append("null");
            return;
        }
        out.append('{');
        boolean first = true;
        for (Method getter : getters) {
            String name = getter.getName();
            String property = name.startsWith("is")
                    ? decapitalize(name.substring(2))
                    : decapitalize(name.substring(3));
            if (!first) {
                out.append(',');
            }
            first = false;
            string(property, out);
            out.append(':');
            try {
                write(getter.invoke(value), out, seen, depth + 1);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Impossibile leggere la proprietà " + property, e);
            }
        }
        for (Field field : fields) {
            if (!first) {
                out.append(',');
            }
            first = false;
            string(field.getName(), out);
            out.append(':');
            try {
                write(field.get(value), out, seen, depth + 1);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Impossibile leggere il campo " + field.getName(), e);
            }
        }
        out.append('}');
        seen.remove(value);
    }

    private static boolean enter(Object value, IdentityHashMap<Object, Boolean> seen) {
        return seen.put(value, Boolean.TRUE) == null;
    }

    private static void number(Number number, StringBuilder out) {
        if (number instanceof Double d && (d.isNaN() || d.isInfinite())) {
            out.append("null");
        } else if (number instanceof Float f && (f.isNaN() || f.isInfinite())) {
            out.append("null");
        } else {
            out.append(number);
        }
    }

    private static String decapitalize(String value) {
        if (value.isEmpty()) {
            return value;
        }
        if (value.length() > 1 && Character.isUpperCase(value.charAt(0)) && Character.isUpperCase(value.charAt(1))) {
            return value;
        }
        return Character.toLowerCase(value.charAt(0)) + value.substring(1);
    }

    private static void string(String value, StringBuilder out) {
        out.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
    }
}
