package com.byterise.central;

import com.byterise.common.ApiException;
import com.byterise.common.CommandRequest;
import com.byterise.common.CommandResponse;
import com.byterise.common.ErrorResponse;
import com.byterise.common.Json;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import com.byterise.common.TelemetryResponse;

public class ElevatorClient {

    private final String baseUrl;
    private final HttpClient httpClient;

    public ElevatorClient(String baseUrl) {
        this.baseUrl = normalizeBaseUrl(baseUrl);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public CommandResponse status() throws IOException, InterruptedException, ApiException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/status"))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return handleResponse(response, 200, CommandResponse.class);
    }

    public TelemetryResponse telemetry() throws IOException, InterruptedException, ApiException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/telemetry"))
                .GET()
                .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return handleResponse(response, 200, TelemetryResponse.class);
    }

    public CommandResponse sendCommand(int callId, int pickupFloor, int destinationFloor)
            throws IOException, InterruptedException, ApiException {
        String jsonPayload = Json.toJson(new CommandRequest(callId, pickupFloor, destinationFloor));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/commands"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return handleResponse(response, 201, CommandResponse.class);
    }

    private <T> T handleResponse(HttpResponse<String> response, int expectedStatus, Class<T> responseType)
        throws ApiException {
        
            int statusCode = response.statusCode();
        String responseBody = response.body();

        if (statusCode == expectedStatus) {
            return Json.fromJson(responseBody, responseType);
        }

        String errorMessage = responseBody;
        
        if (responseBody != null && !responseBody.isBlank()) {
            try {
                ErrorResponse errorResponse = Json.fromJson(responseBody, ErrorResponse.class);
                if (errorResponse != null && errorResponse.getMessage() != null && !errorResponse.getMessage().isBlank()) {
                 errorMessage = errorResponse.getMessage();
                }
            } catch (RuntimeException ignored) {
                // Κρατάμε το raw responseBody αν δεν είναι έγκυρο ErrorResponse JSON
            }
        }

    throw new ApiException(statusCode, errorMessage);
}

    private static String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null) {
            throw new IllegalArgumentException("baseUrl must not be null");
        }
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }
}
