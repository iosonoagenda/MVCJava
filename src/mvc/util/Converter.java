package mvc.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Converte i parametri HTTP (sempre stringhe) nei tipi dei parametri
 * dei metodi controller.
 */
public final class Converter {

    private Converter() {
    }

    /**
     * Converte {@code value} nel tipo {@code target}.
     *
     * @throws IllegalArgumentException se il valore non è convertibile
     *                                  o se manca un parametro primitivo
     */
    public static Object convert(String value, Class<?> target) {
        if (target == String.class || target == CharSequence.class || target == Object.class) {
            return value;
        }
        if (value == null) {
            if (target.isPrimitive()) {
                throw new IllegalArgumentException("parametro obbligatorio mancante (" + target.getSimpleName() + ")");
            }
            return null;
        }
        String text = value.trim();
        if (target == int.class || target == Integer.class) {
            return Integer.parseInt(text);
        }
        if (target == long.class || target == Long.class) {
            return Long.parseLong(text);
        }
        if (target == double.class || target == Double.class) {
            return Double.parseDouble(text);
        }
        if (target == float.class || target == Float.class) {
            return Float.parseFloat(text);
        }
        if (target == short.class || target == Short.class) {
            return Short.parseShort(text);
        }
        if (target == byte.class || target == Byte.class) {
            return Byte.parseByte(text);
        }
        if (target == boolean.class || target == Boolean.class) {
            return toBoolean(text);
        }
        if (target == char.class || target == Character.class) {
            if (value.isEmpty()) {
                throw new IllegalArgumentException("carattere mancante");
            }
            return value.charAt(0);
        }
        if (target == UUID.class) {
            return UUID.fromString(text);
        }
        if (target == LocalDate.class) {
            return LocalDate.parse(text);
        }
        if (target == LocalDateTime.class) {
            return LocalDateTime.parse(text);
        }
        if (target == LocalTime.class) {
            return LocalTime.parse(text);
        }
        if (target == BigDecimal.class) {
            return new BigDecimal(text);
        }
        if (target == BigInteger.class) {
            return new BigInteger(text);
        }
        if (target.isEnum()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object result = Enum.valueOf((Class<? extends Enum>) target, text);
            return result;
        }
        throw new IllegalArgumentException("tipo non supportato: " + target.getName());
    }

    private static boolean toBoolean(String value) {
        return switch (value.toLowerCase()) {
            case "true", "on", "1", "yes", "si", "sì" -> true;
            case "false", "off", "0", "no" -> false;
            default -> throw new IllegalArgumentException("valore booleano non valido: " + value);
        };
    }
}
