package com.byterise.ui;

import com.byterise.common.ApiException;
import com.byterise.common.CallRequest;
import com.byterise.common.CallResponse;
import com.byterise.common.ErrorResponse;
import com.byterise.common.Json;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;


public class CentralClient {

    private final String baseUrl;
    private final HttpClient httpClient;

    public CentralClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public CallResponse call(int fromFloor, int toFloor) throws IOException, InterruptedException,  ApiException {
        String jsonPayload = Json.toJson(new CallRequest(fromFloor, toFloor));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/calls/"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();
        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        int statusCode = response.statusCode();
        String responseBody = response.body();

        if (statusCode == 201) {
            return Json.fromJson(responseBody, CallResponse.class);
        }

        String errorMessage = responseBody;
        try {
            ErrorResponse errorResponse = Json.fromJson(errorMessage, ErrorResponse.class);
            if (errorResponse != null && errorResponse.getMessage() != null) {
                errorMessage = errorResponse.getMessage();
            }
        } catch (RuntimeException e) {
            //fallback
        }
        throw new ApiException(statusCode, errorMessage);
    } 
    public String requestElevator(int fromFloor, int toFloor) throws IOException, InterruptedException, ApiException {
        return call(fromFloor, toFloor).getAssignedElevator();
    }
}
