package utility;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import exceptions.JsonParseException;

/**
 * Минималистичный парсер JSON без сторонних библиотек.
 * <p></p>
 * Поддерживает: объекты, массивы, строки, числа, null, true/false.
 */
public class Json {

    /**
     * Парсит JSON-строку в дерево объектов: Map/List/String/Number/Boolean/null.
     *
     * @param text json-текст
     * @return разобранный объект
     */
    public static Object parse(String text) {
        if (text == null) {
            throw new JsonParseException("JSON text is null");
        }
        Parser p = new Parser(text);
        Object value = p.parseValue();
        p.skipWhitespace();
        if (!p.isEnd()) {
            throw new JsonParseException("Лишние данные после конца JSON на позиции " + p.pos);
        }
        return value;
    }

    private static class Parser {
        private final String s;
        private int pos = 0;

        Parser(String s) {
            this.s = s;
        }

        boolean isEnd() {
            return pos >= s.length();
        }

        void skipWhitespace() {
            while (!isEnd()) {
                char c = s.charAt(pos);
                if (c == ' ' || c == '\n' || c == '\r' || c == '\t') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        Object parseValue() {
            skipWhitespace();
            if (isEnd()) throw new JsonParseException("Неожиданный конец JSON");

            char c = s.charAt(pos);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't' || c == 'f') return parseBoolean();
            if (c == 'n') return parseNull();
            if (c == '-' || (c >= '0' && c <= '9')) return parseNumber();

            throw new JsonParseException("Неожиданный символ '" + c + "' на позиции " + pos);
        }

        Map<String, Object> parseObject() {
            expect('{');
            skipWhitespace();
            Map<String, Object> obj = new LinkedHashMap<>();

            if (peek('}')) {
                pos++;
                return obj;
            }

            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                obj.put(key, value);

                skipWhitespace();
                if (peek('}')) {
                    pos++;
                    break;
                }
                expect(',');
            }
            return obj;
        }

        List<Object> parseArray() {
            expect('[');
            skipWhitespace();
            List<Object> arr = new ArrayList<>();

            if (peek(']')) {
                pos++;
                return arr;
            }

            while (true) {
                Object value = parseValue();
                arr.add(value);

                skipWhitespace();
                if (peek(']')) {
                    pos++;
                    break;
                }
                expect(',');
            }
            return arr;
        }

        String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (!isEnd()) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    break;
                }
                if (c == '\\') {
                    if (isEnd()) throw new JsonParseException("Незавершённая escape-последовательность");
                    char e = s.charAt(pos++);
                    switch (e) {
                        case '"':
                            sb.append('"');
                            break;
                        case '\\':
                            sb.append('\\');
                            break;
                        case '/':
                            sb.append('/');
                            break;
                        case 'b':
                            sb.append('\b');
                            break;
                        case 'f':
                            sb.append('\f');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            if (pos + 4 > s.length()) throw new JsonParseException("Некорректный \\u escape");
                            String hex = s.substring(pos, pos + 4);
                            pos += 4;
                            try {
                                sb.append((char) Integer.parseInt(hex, 16));
                            } catch (NumberFormatException ex) {
                                throw new JsonParseException("Некорректный hex в \\u: " + hex);
                            }
                            break;
                        default:
                            throw new JsonParseException("Некорректный escape: \\" + e);
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        Object parseNumber() {
            int start = pos;
            if (peek('-')) pos++;

            while (!isEnd() && Character.isDigit(s.charAt(pos))) pos++;

            boolean isDouble = false;
            if (!isEnd() && s.charAt(pos) == '.') {
                isDouble = true;
                pos++;
                while (!isEnd() && Character.isDigit(s.charAt(pos))) pos++;
            }

            if (!isEnd()) {
                char c = s.charAt(pos);
                if (c == 'e' || c == 'E') {
                    isDouble = true;
                    pos++;
                    if (!isEnd() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) pos++;
                    while (!isEnd() && Character.isDigit(s.charAt(pos))) pos++;
                }
            }

            String num = s.substring(start, pos);
            try {
                if (isDouble) {
                    return Double.parseDouble(num);
                } else {
                    long l = Long.parseLong(num);
                    if (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) return (int) l;
                    return l;
                }
            } catch (NumberFormatException e) {
                throw new JsonParseException("Некорректное число: " + num);
            }
        }

        Boolean parseBoolean() {
            if (s.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (s.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            throw new JsonParseException("Некорректное значение boolean на позиции " + pos);
        }

        Object parseNull() {
            if (s.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            throw new JsonParseException("Некорректное значение null на позиции " + pos);
        }

        void expect(char ch) {
            skipWhitespace();
            if (isEnd() || s.charAt(pos) != ch) {
                throw new JsonParseException("Ожидался '" + ch + "' на позиции " + pos);
            }
            pos++;
        }

        boolean peek(char ch) {
            return !isEnd() && s.charAt(pos) == ch;
        }
    }
}