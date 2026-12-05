package com.byterise.elevator;

import com.byterise.common.CommandResponse;
import com.byterise.common.ElevatorState;
import com.byterise.common.HttpStatus;
import com.byterise.common.Json;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class ElevatorServerTest {

    private static final char ELEVATOR_CHAR = 'A';
    private static final String ELEVATOR_ID = "A";
    private static final int FLOORS = 10;
    private static final int CAPACITY = 10;

    private HttpServer server;
    private HttpClient client;
    private StubElevatorController controller;
    private String baseUrl;

    @BeforeEach
    void setUp() throws IOException {
        int port = ElevatorServer.portFor(ELEVATOR_CHAR);
        controller = new StubElevatorController(ELEVATOR_ID, CAPACITY);
        server = ElevatorServer.start(port, controller, FLOORS);
        client = HttpClient.newHttpClient();
        baseUrl = "http://localhost:" + port;
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void portForValidAndInvalidIds() {
        assertEquals(8001, ElevatorServer.portFor('A'));
        assertEquals(8003, ElevatorServer.portFor('C'));
        assertThrows(IllegalArgumentException.class, () -> ElevatorServer.portFor('a'));
    }

    @Test
    void getStatusReturns200WithElevatorIdAndIdle() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/status"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.OK, response.statusCode());
        CommandResponse status = Json.fromJson(response.body(), CommandResponse.class);
        assertEquals(ELEVATOR_ID, status.getElevatorId());
        assertEquals(ElevatorState.IDLE, status.getElevatorState());
    }

    @Test
    void postValidCommandReturns201AndIncludesNextStops() throws Exception {
        String body = "{\"callId\":1,\"pickupFloor\":3,\"destinationFloor\":7}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/commands"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.CREATED, response.statusCode());
        CommandResponse created = Json.fromJson(response.body(), CommandResponse.class);
        assertTrue(created.getNextStops().contains(3));
        assertTrue(created.getNextStops().contains(7));
    }

    @Test
    void postSamePickupAndDestinationFloorReturns400() throws Exception {
        String body = "{\"callId\":1,\"pickupFloor\":4,\"destinationFloor\":4}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/commands"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode());
    }

    @Test
    void postWithoutCallIdReturns400() throws Exception {
        String body = "{\"pickupFloor\":3,\"destinationFloor\":7}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/commands"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode());
    }

    @Test
    void postWhenInMaintenanceReturns503() throws Exception {
        controller.setMaintenance(true);

        String body = "{\"callId\":1,\"pickupFloor\":3,\"destinationFloor\":7}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/commands"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.statusCode());
    }

    @Test
    void postToStatusEndpointReturns400() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/status"))
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode());
    }
}
