package com.example.util;

public final class HtmlUtil {
    private HtmlUtil() { }

    public static String escape(Object value) {
        if (value == null) return "";
        String s = value.toString();
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#x27;");
    }
}
