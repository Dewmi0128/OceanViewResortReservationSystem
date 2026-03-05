package server.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonUtil {

    // Extracts a simple string field from JSON like {"username":"admin"}
    public static String getString(String json, String key) {
        if (json == null) return null;

        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"(.*?)\"");
        Matcher m = p.matcher(json);

        if (m.find()) return m.group(1);
        return null;
    }

    // Minimal safe JSON string escaping
    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}