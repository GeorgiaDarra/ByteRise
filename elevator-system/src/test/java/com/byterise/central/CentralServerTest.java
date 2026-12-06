package com.byterise.central;
import com.sun.net.httpserver.HttpServer;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.byterise.common.CommandResponse;
import com.byterise.common.Json;

public class CentralServerTest{
    private HttpServer server;
    private HttpClient client= HttpClient.newHttpClient();
    private String base;
    @BeforeEach
    public void setUp() throws Exception{
        startServer(false);
    }
    @AfterEach
    public void tearDown(){
        server.stop(0);
    }
    private void startServer(boolean stubFails)throws Exception{
        server = CentralServer.start(0, new StubCentralService(stubFails), 10);
        base = "http://localhost:" + server.getAddress().getPort();
    }
    private HttpResponse<String> post(String path, String json) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path)).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base+path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());    
    }
    @Test
    public void validCallReturns201WithElevatorA() throws Exception {
        HttpResponse<String> response = post("/api/calls", "{\"fromFloor\":3,\"toFloor\":7}");
        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("\"assignedElevator\":\"A\""));
    }
    @Test
    public void sameFromAndToFloorReturns400() throws Exception{
        HttpResponse<String> response = post("/api/calls", "{\"fromFloor\":3,\"toFloor\":3}");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("SAME_FLOOR"));

    }
    @Test
    public void floorOutOfRangeReturns400() throws Exception {
        HttpResponse<String> response = post("/api/calls", "{\"fromFloor\":3,\"toFloor\":10}");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("FLOOR_OUT_OF_RANGE"));
    }
    @Test
    public void invalidJsonreturns400() throws Exception{
        HttpResponse<String> response = post("/api/calls", "{this is not json");
        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("INVALID_REQUEST"));
    } 
    @Test
    public void failingServiceReturns503WithMessage() throws Exception {
        server.stop(0);
        startServer(true);

        HttpResponse<String> response = post ("/api/calls", "{\"fromFloor\":3,\"toFloor\":7}");
        assertEquals(503, response.statusCode());
        assertTrue(response.body().contains("No elevator available"));
    }

    @Test
    public void getOnCallsReturn400() throws Exception{
        HttpResponse<String> response = get("/api/calls");
        assertEquals(400, response.statusCode());
    }    
    @Test
    public void getElevatorsReturnsListofTwo() throws Exception{
        HttpResponse<String> response = get ("/api/elevators");
        assertEquals(200, response.statusCode());
        CommandResponse[] elevators = Json.fromJson(response.body(), CommandResponse[].class);
        assertEquals(2, elevators.length);
    }
    @Test
    public void missingFieldReturns400() throws Exception {
    HttpResponse<String> response = post("/api/calls", "{\"fromFloor\":3}");
    assertEquals(400, response.statusCode());
    assertTrue(response.body().contains("INVALID_REQUEST"));
    }

    @Test
    public void consecutiveValidCallsIncrementCallIdAndInvalidDoesNotConsume() throws Exception {
        // 1ο εγκυρο αιτημα
        HttpResponse<String> res1 = post("/api/calls", "{\"fromFloor\":3,\"toFloor\":7}");
        assertEquals(201, res1.statusCode());
        assertTrue(res1.body().contains("\"callId\":1"));

        // ακυρο αιτημα
        HttpResponse<String> resInvalid = post("/api/calls", "{\"fromFloor\":3,\"toFloor\":3}");
        assertEquals(400, resInvalid.statusCode());

        // 2ο εγκυρο αιτημα
        HttpResponse<String> res2 = post("/api/calls", "{\"fromFloor\":2,\"toFloor\":5}");
        assertEquals(201, res2.statusCode());
        assertTrue(res2.body().contains("\"callId\":2"));
    }
}

