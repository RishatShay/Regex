package automata.web;

/**
 * Bare-bones JSON helper for the handful of flat, string-only objects the web UI
 * exchanges with the server. Not a general purpose JSON library on purpose.
 */
public class JsonUtil {

    public static String field(String json, String name) {
        String key = "\"" + name + "\"";
        int keyIndex = json.indexOf(key);
        if (keyIndex < 0) return null;

        int colon = json.indexOf(':', keyIndex + key.length());
        int valueStart = json.indexOf('"', colon + 1) + 1;

        StringBuilder value = new StringBuilder();
        int i = valueStart;
        while (i < json.length() && json.charAt(i) != '"') {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char escaped = json.charAt(i + 1);
                value.append(switch (escaped) {
                    case 'n' -> '\n';
                    case 'r' -> '\r';
                    case 't' -> '\t';
                    default -> escaped;
                });
                i += 2;
            } else {
                value.append(c);
                i++;
            }
        }
        return value.toString();
    }

    public static String object(String... keysAndValues) {
        StringBuilder json = new StringBuilder("{");
        for (int i = 0; i < keysAndValues.length; i += 2) {
            if (i > 0) json.append(",");
            json.append('"').append(keysAndValues[i]).append("\":\"")
                    .append(escape(keysAndValues[i + 1])).append('"');
        }
        return json.append("}").toString();
    }

    private static String escape(String raw) {
        StringBuilder out = new StringBuilder();
        for (char c : raw.toCharArray()) {
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
