package skillgap.web;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Wraps an HttpExchange and parses query string / form body parameters. */
public class Request {
    private final String method;
    private final String path;
    private final Map<String, String> params = new HashMap<>();

    public Request(HttpExchange ex) throws IOException {
        this.method = ex.getRequestMethod();
        this.path = ex.getRequestURI().getPath();
        parse(ex.getRequestURI().getRawQuery());
        if ("POST".equals(method)) {
            parse(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private void parse(String raw) {
        if (raw == null || raw.isEmpty()) return;
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            String k = URLDecoder.decode(eq < 0 ? pair : pair.substring(0, eq), StandardCharsets.UTF_8);
            String v = eq < 0 ? "" : URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            params.put(k, v);
        }
    }

    public String method() { return method; }
    public String path() { return path; }
    public boolean isPost() { return "POST".equals(method); }
    public String param(String name) { return params.getOrDefault(name, ""); }

    public int intParam(String name, int fallback) {
        try { return Integer.parseInt(param(name).trim()); }
        catch (NumberFormatException e) { return fallback; }
    }
}
