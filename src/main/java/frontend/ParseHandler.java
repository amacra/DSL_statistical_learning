package frontend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import dsl.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ParseHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // Ensure we are receiving a POST request
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        // 1) Read DSL text sent by fetch()
        String dslText = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        // 2) CALL PARSER
        String result = DslParseService.parseToString(dslText);

        // Return the parsing result
        byte[] bytes = result.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}
