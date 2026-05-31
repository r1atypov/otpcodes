package org.example.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class HttpUtil {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static <T> T readJson(HttpExchange exchange, Class<T> clazz) throws IOException {
        return MAPPER.readValue(exchange.getRequestBody(), clazz);
    }

    public static void writeJson(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] resp = MAPPER.writeValueAsBytes(body);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, resp.length);
        exchange.getResponseBody().write(resp);
        exchange.close();
    }

    public static void methodNotAllowed(HttpExchange exchange) throws IOException {
        exchange.sendResponseHeaders(405, -1);
        exchange.close();
    }
}
