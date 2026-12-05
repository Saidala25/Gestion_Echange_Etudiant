package com.example.util;

/** Petites fonctions d'échappement pour les vues JSP sans langage de tags. */
public final class HtmlUtil {
    private HtmlUtil() { }

    public static String escape(Object value) {
        if (value == null) return "";
        String s = value.toString();
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#x27;");
    }
}
