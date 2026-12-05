package com.byterise.elevator;
import com.byterise.common.CommandRequest;
import com.byterise.common.CommandResponse;
import com.byterise.common.HttpStatus;
import com.byterise.common.Json;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class CommandsHandler implements HttpHandler {

    private final ElevatorController controller;
    private final int floors;

    public CommandsHandler(ElevatorController controller, int floors) {
        this.controller = controller;
        this.floors = floors;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendError(exchange, HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Method not allowed");
                return;
            }

            String rawBody;
            try (InputStream is = exchange.getRequestBody()) {
                rawBody = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }

            if (rawBody.isBlank()) {
                sendError(exchange, HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Empty request body");
                return;
            }

            CommandRequest request;
            try {
                request = Json.fromJson(rawBody, CommandRequest.class);
            } catch (Exception e) {
                sendError(exchange, HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Invalid JSON");
                return;
            }
            if (request == null || request.getCallId() < 1) {
                sendError(exchange, HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Invalid command request");
                return;
            }

            int origin = request.getPickupFloor();
            int destination = request.getDestinationFloor();

            if (!isValidFloor(origin) || !isValidFloor(destination)) {
                sendError(
                        exchange,
                        HttpStatus.BAD_REQUEST,
                        "FLOOR_OUT_OF_RANGE",
                        "Floor must be between 0 and " + (floors - 1)
                );
                return;
            }

            if (origin == destination) {
                sendError(
                        exchange,
                        HttpStatus.BAD_REQUEST,
                        "SAME_FLOOR",
                        "Pickup floor and destination floor must be different"
                );
                return;
            }

            try {
                CommandResponse response = controller.addCommand(
                        request.getCallId(),
                        origin,
                        destination
                );
                String jsonResponse = Json.toJson(response);
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                sendResponse(exchange, HttpStatus.CREATED, jsonResponse);
            } catch (ElevatorFullException e) {
                sendError(exchange, HttpStatus.CONFLICT, "ELEVATOR_FULL", e.getMessage());
            } catch (ElevatorOutOfServiceException e) {
                sendError(exchange, HttpStatus.SERVICE_UNAVAILABLE, "ELEVATOR_OUT_OF_SERVICE", e.getMessage());
            }

        }
    }

    private boolean isValidFloor(int floor) {
        return floor >= 0 && floor < floors;
    }

    private void sendError(HttpExchange exchange, int statusCode, String errorCode, String message) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        String body = "{\"error\":\"" + escapeJson(errorCode) + "\",\"message\":\"" + escapeJson(message) + "\"}";
        sendResponse(exchange, statusCode, body);
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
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
