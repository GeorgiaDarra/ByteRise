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
                sendResponse(exchange, HttpStatus.BAD_REQUEST, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String rawBody;
            try (InputStream is = exchange.getRequestBody()) {
                rawBody = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }

            if (rawBody.isBlank()) {
                sendResponse(exchange, HttpStatus.BAD_REQUEST, "{\"error\":\"Empty request body\"}");
                return;
            }

            CommandRequest request;
            try {
                request = Json.fromJson(rawBody, CommandRequest.class);
            } catch (Exception e) {
                sendResponse(exchange, HttpStatus.BAD_REQUEST, "{\"error\":\"Invalid JSON\"}");
                return;
            }

            if (request == null || !isValidRequest(request)) {
                sendResponse(exchange, HttpStatus.BAD_REQUEST, "{\"error\":\"Invalid command request\"}");
                return;
            }

            try {
                CommandResponse response = controller.addCommand(
                        request.getCallId(),
                        request.getPickupFloor(),
                        request.getDestinationFloor()
                );
                String jsonResponse = Json.toJson(response);
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                sendResponse(exchange, HttpStatus.CREATED, jsonResponse);
            } catch (ElevatorFullException e) {
                sendResponse(exchange, HttpStatus.CONFLICT, "{\"message\":\"" + escapeJson(e.getMessage()) + "\"}");
            } catch (ElevatorOutOfServiceException e) {
                sendResponse(exchange, HttpStatus.SERVICE_UNAVAILABLE, "{\"message\":\"" + escapeJson(e.getMessage()) + "\"}");
            }
        }
    }

    private boolean isValidRequest(CommandRequest request) {
        int callId = request.getCallId();
        int origin = request.getPickupFloor();
        int destination = request.getDestinationFloor();
        if (callId < 1) {
            return false;
        }
        if (origin < 1 || origin > floors || destination < 1 || destination > floors) {
            return false;
        }
        if (origin == destination) {
            return false;
        }
        return true;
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
