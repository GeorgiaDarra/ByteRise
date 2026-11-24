package com.byterise.client;

import com.byterise.common.ApiException;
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
   public String requestElevator(int source, int destination) throws IOException, InterruptedException, ApiException {
    String jsonPayload = String.format("{\"source\": %d, \"destination\": %d", source, destination);

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(baseUrl + "/api/calls"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
            .build();
    
    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    int statusCode = response.statusCode();
    String responseBody = response.body();

    if (statusCode == 201) {
        return responseBody;
    }

    String errorMessage = responseBody;
    if (responseBody != null && responseBody.contains("message")) {
        errorMessage = responseBody;
    }
    throw new ApiException(statusCode, errorMessage);
   }
}
