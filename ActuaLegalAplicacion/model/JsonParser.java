package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Parser JSON pequeño, sin dependencias externas, para las respuestas CPNU. */
final class JsonParser {
    private final String json;
    private int posicion;

    private JsonParser(String json) {
        this.json = json;
    }

    static Object parse(String json) {
        JsonParser parser = new JsonParser(json);
        Object value = parser.readValue();
        parser.skipWhitespace();
        if (parser.posicion != json.length()) {
            throw parser.error("Contenido sobrante al final del JSON");
        }
        return value;
    }

    private Object readValue() {
        skipWhitespace();
        if (posicion >= json.length()) {
            throw error("Valor JSON inesperado al final del contenido");
        }
        char actual = json.charAt(posicion);
        if (actual == '{') return readObject();
        if (actual == '[') return readArray();
        if (actual == '"') return readString();
        if (actual == 't') return readLiteral("true", Boolean.TRUE);
        if (actual == 'f') return readLiteral("false", Boolean.FALSE);
        if (actual == 'n') return readLiteral("null", null);
        if (actual == '-' || Character.isDigit(actual)) return readNumber();
        throw error("Token JSON invalido");
    }

    private Map<String, Object> readObject() {
        Map<String, Object> result = new LinkedHashMap<>();
        posicion++;
        skipWhitespace();
        if (take('}')) return result;
        do {
            skipWhitespace();
            if (posicion >= json.length() || json.charAt(posicion) != '"') {
                throw error("Se esperaba una clave de objeto");
            }
            String key = readString();
            skipWhitespace();
            expect(':');
            result.put(key, readValue());
            skipWhitespace();
            if (take('}')) return result;
            expect(',');
        } while (true);
    }

    private List<Object> readArray() {
        List<Object> result = new ArrayList<>();
        posicion++;
        skipWhitespace();
        if (take(']')) return result;
        do {
            result.add(readValue());
            skipWhitespace();
            if (take(']')) return result;
            expect(',');
        } while (true);
    }

    private String readString() {
        expect('"');
        StringBuilder result = new StringBuilder();
        while (posicion < json.length()) {
            char actual = json.charAt(posicion++);
            if (actual == '"') return result.toString();
            if (actual != '\\') {
                result.append(actual);
                continue;
            }
            if (posicion >= json.length()) throw error("Escape JSON incompleto");
            char escaped = json.charAt(posicion++);
            switch (escaped) {
                case '"': result.append('"'); break;
                case '\\': result.append('\\'); break;
                case '/': result.append('/'); break;
                case 'b': result.append('\b'); break;
                case 'f': result.append('\f'); break;
                case 'n': result.append('\n'); break;
                case 'r': result.append('\r'); break;
                case 't': result.append('\t'); break;
                case 'u': result.append(readUnicodeEscape()); break;
                default: throw error("Escape JSON invalido");
            }
        }
        throw error("Cadena JSON sin cerrar");
    }

    private char readUnicodeEscape() {
        if (posicion + 4 > json.length()) throw error("Escape Unicode incompleto");
        try {
            char value = (char) Integer.parseInt(json.substring(posicion, posicion + 4), 16);
            posicion += 4;
            return value;
        } catch (NumberFormatException ex) {
            throw error("Escape Unicode invalido");
        }
    }

    private Object readNumber() {
        int inicio = posicion;
        take('-');
        readDigits();
        boolean decimal = false;
        if (take('.')) {
            decimal = true;
            readDigits();
        }
        if (take('e') || take('E')) {
            decimal = true;
            if (!take('+')) take('-');
            readDigits();
        }
        String numero = json.substring(inicio, posicion);
        try {
            if (decimal) return Double.valueOf(numero);
            return Long.valueOf(numero);
        } catch (NumberFormatException ex) {
            throw error("Numero JSON invalido");
        }
    }

    private void readDigits() {
        int inicio = posicion;
        while (posicion < json.length() && Character.isDigit(json.charAt(posicion))) posicion++;
        if (inicio == posicion) throw error("Se esperaba un digito");
    }

    private Object readLiteral(String literal, Object value) {
        if (!json.regionMatches(posicion, literal, 0, literal.length())) {
            throw error("Literal JSON invalido");
        }
        posicion += literal.length();
        return value;
    }

    private boolean take(char expected) {
        if (posicion < json.length() && json.charAt(posicion) == expected) {
            posicion++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        if (!take(expected)) throw error("Se esperaba '" + expected + "'");
    }

    private void skipWhitespace() {
        while (posicion < json.length() && Character.isWhitespace(json.charAt(posicion))) posicion++;
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(message + " en posicion " + posicion);
    }
}
