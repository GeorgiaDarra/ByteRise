
package com.byterise.elevator;

import com.byterise.common.HttpStatus;
import com.byterise.common.Json;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class TelemetryHandler implements HttpHandler {

    private final ElevatorController controller;

    public TelemetryHandler(ElevatorController controller) {
        this.controller = controller;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendError(exchange, HttpStatus.BAD_REQUEST,
                        "INVALID_REQUEST", "Method not allowed");
                return;
            }

            String body = Json.toJson(controller.telemetry());

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json; charset=UTF-8");

            sendResponse(exchange, HttpStatus.OK, body);
        }
    }

    private void sendError(HttpExchange exchange, int statusCode,
                           String errorCode, String message) throws IOException {
        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        String errorBody = "{\"error\":\"" + escapeJson(errorCode)
                + "\",\"message\":\"" + escapeJson(message) + "\"}";

        sendResponse(exchange, statusCode, errorBody);
    }

    private void sendResponse(HttpExchange exchange, int statusCode,
                              String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String escapeJson(String text) {
        if (text == null) {
            return "";
        }

        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
