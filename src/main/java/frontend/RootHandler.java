package frontend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class RootHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // System.out.println("RootHandler got: " + exchange.getRequestURI().getPath());

        InputStream is = getClass().getResourceAsStream("/frontend/index.html");
        if (is == null) throw new RuntimeException("Missing /frontend/index.html");

        String html = new String(is.readAllBytes(), StandardCharsets.UTF_8);

        // Convert the HTML into byte format
        byte[] responseBytes = html.getBytes(StandardCharsets.UTF_8);

        // Communicates to browser: this response is HTML and is encoded in UTF-8
        exchange.getResponseHeaders()
                .set("Content-Type", "text/html; charset=utf-8");

        // Send 'OK', along with expected length of response
        exchange.sendResponseHeaders(200, responseBytes.length);

        // Write the HTML to the webpage
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }
}
