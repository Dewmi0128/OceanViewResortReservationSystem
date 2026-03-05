package client.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonMini {

    // Extracts a string value from JSON like {"message":"Login successful"}
    public static String getString(String json, String key) {
        if (json == null) return null;
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"(.*?)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    public static boolean getBoolean(String json, String key) {
        if (json == null) return false;
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(true|false)");
        Matcher m = p.matcher(json);
        return m.find() && "true".equalsIgnoreCase(m.group(1));
    }

    // Escape for putting user text inside JSON safely
    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}