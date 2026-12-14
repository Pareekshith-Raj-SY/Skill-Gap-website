package skillgap.web;

/** Small helpers for safe HTML output. */
public final class Html {
    private Html() {}

    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** Only allow http(s) links so a saved resource URL can never run script. */
    public static boolean isSafeUrl(String url) {
        return url != null && (url.startsWith("http://") || url.startsWith("https://"));
    }
}
