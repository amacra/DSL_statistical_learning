package frontend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class MarkdownHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // TODO replace this with the real markdown file handling
        String fakeMarkdown = """
            # Analysis Report
            
            ## Summary
            - Rows filtered: 120
            - Category: Electronics
            
            ## Table
            
            | Product | Sales |
            |---------|-------|
            | TV      | 5000  |
            | Laptop  | 3000  |
            
            ## Notes
            This is a **fake markdown** preview generated for testing.
            """;

        byte[] bytes = fakeMarkdown.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/markdown; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}
