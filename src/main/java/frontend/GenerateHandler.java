package frontend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import dsl.DslParseService;
import dsl.PipelineService;

import java.io.IOException;
import java.nio.channels.Pipe;
import java.nio.charset.StandardCharsets;

public class GenerateHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // Ensure we are receiving a POST request
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        // 1) Read DSL text sent by fetch()
        String dslText = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        // 2) Call the R code pipeline
        try {
            String markdown = PipelineService.runPipeline(dslText);
            byte[] bytes = markdown.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/markdown; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        } catch (Exception e) {
            // Log it so you can see the real reason in terminal
            e.printStackTrace();
            String msg = "Server error: " + e.getClass().getSimpleName() + ": " + e.getMessage();
            byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.sendResponseHeaders(500, bytes.length);
            exchange.getResponseBody().write(bytes);
        } finally {
            exchange.getResponseBody().close();
        }
    }
}
