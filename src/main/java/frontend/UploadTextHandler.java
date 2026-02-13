package frontend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class UploadTextHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // Check that we are receiving a POST request
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        // Read JSON body as text
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        // TODO check over -- does it work without this
        // Very small "JSON parsing" (no deps) - expects:
        // {"filename":"X.csv","content":"..."}
        String filename = extractJsonString(body, "filename");
        String content  = extractJsonString(body, "content");

        if (filename == null || content == null) {
            sendText(exchange, 400, "Bad request: expected JSON with filename + content");
            return;
        }

        String safeName = sanitizeFilename(filename);
        if (safeName == null) {
            sendText(exchange, 400, "Bad filename. Use only letters, numbers, ., _, - and must end with .csv");
            return;
        }

        // Create ./output/uploads if missing
        Path uploadDir = Paths.get("output/uploads");
        Files.createDirectories(uploadDir);

        // Save file
        Path outPath = uploadDir.resolve(safeName);
        Files.writeString(outPath, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        sendText(exchange, 200, "Uploaded: " + safeName);
    }


    // ---- Helpers ----

    private static void sendText(HttpExchange exchange, int status, String msg) throws IOException {
        byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }

    // Minimal JSON string extractor: pulls value for a key like "filename" from {"filename":"...","content":"..."}
    // Handles escaped \" and \\ and \n, \r, \t.
    private static String extractJsonString(String json, String key) {
        String needle = "\"" + key + "\"";
        int k = json.indexOf(needle);
        if (k < 0) return null;

        int colon = json.indexOf(':', k + needle.length());
        if (colon < 0) return null;

        int firstQuote = json.indexOf('"', colon + 1);
        if (firstQuote < 0) return null;

        StringBuilder sb = new StringBuilder();
        boolean escaping = false;
        for (int i = firstQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaping) {
                switch (c) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: sb.append(c); break;
                }
                escaping = false;
            } else {
                if (c == '\\') escaping = true;
                else if (c == '"') return sb.toString();
                else sb.append(c);
            }
        }
        return null;
    }

    private static String sanitizeFilename(String name) {
        // Strip any path parts (prevents ../ tricks)
        name = name.replace("\\", "/");
        if (name.contains("/")) {
            name = name.substring(name.lastIndexOf('/') + 1);
        }

        // Must end with .csv
        if (!name.toLowerCase().endsWith(".csv")) return null;

        // Allow only safe chars
        if (!name.matches("[A-Za-z0-9._-]+")) return null;

        return name;
    }
}
