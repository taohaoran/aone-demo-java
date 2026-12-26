package com.aone;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.Executors;

public class App {
    public static String statusPayload(String status) {
        return "{\"service\":\"aone-demo-java\",\"status\":\"" + status + "\",\"time\":\"" + Instant.now() + "\"}";
    }

    private static void writeJson(HttpExchange ex, int code, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.createContext("/healthz", ex -> writeJson(ex, 200, statusPayload("ok")));
        server.createContext("/readyz", ex -> writeJson(ex, 200, statusPayload("ready")));
        server.createContext("/", ex -> writeJson(ex, 200, statusPayload("hello-from-java")));
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("{\"event\":\"shutdown\",\"service\":\"aone-demo-java\"}");
            server.stop(2);
        }));
        System.out.println("{\"event\":\"started\",\"service\":\"aone-demo-java\",\"port\":" + port + "}");
        server.start();
    }
}
