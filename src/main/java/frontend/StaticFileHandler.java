package frontend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;

public class StaticFileHandler implements HttpHandler {

    private final String resourcePath;
    private final String contentType;

    public StaticFileHandler(String resourcePath, String contentType) {
        this.resourcePath = resourcePath;
        this.contentType = contentType;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // System.out.println("Looking for resource: " + resourcePath);

        // System.out.println("StaticFileHandler got: " + exchange.getRequestURI().getPath()
        //        + " serving resource " + resourcePath);

        InputStream inputStream = getClass().getResourceAsStream(resourcePath);

        if (inputStream == null) {
            exchange.sendResponseHeaders(404, -1);
            return;
        }

        byte[] bytes = inputStream.readAllBytes();
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.getResponseBody().close();
    }
}
