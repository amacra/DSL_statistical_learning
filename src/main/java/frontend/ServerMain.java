package frontend;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class ServerMain {

    public static void main(String[] args) throws IOException {
        int port = 8000;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/script.js", new StaticFileHandler("/frontend/script.js", "application/javascript"));
        server.createContext("/styles.css", new StaticFileHandler("/frontend/styles.css", "text/css"));
        server.createContext("/", new RootHandler());
        server.createContext("/parse", new ParseHandler());
        server.createContext("/uploadText", new UploadTextHandler());
        server.createContext("/generateMarkdown", new MarkdownHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("Server running at http://localhost:" + port);
    }
}
