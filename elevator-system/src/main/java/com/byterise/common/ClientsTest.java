
package com.byterise.common;

import com.byterise.central.CentralServer;
import com.byterise.central.ElevatorClient;
import com.byterise.elevator.ElevatorServer;
import com.byterise.central.StubCentralService;
import com.byterise.elevator.StubElevatorController;
import com.byterise.ui.CentralClient;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientsTest {

    private static final int FLOORS = 10;
    private static final int CAPACITY = 10;
    private static final String ELEVATOR_ID = "A";

    private StubElevatorController elevatorController;
    private HttpServer elevatorServer;
    private HttpServer centralServer;

    private CentralClient centralClient;
    private ElevatorClient elevatorClient;

    @BeforeEach
    void setUp() throws IOException {
        elevatorController = new StubElevatorController(ELEVATOR_ID, CAPACITY);
        elevatorServer = ElevatorServer.start(0, elevatorController, FLOORS);
        int elevatorPort = elevatorServer.getAddress().getPort();

        // Αν στο repo ο CentralServer.start έχει διαφορετική υπογραφή ή stub,
        // προσαρμόζεις εδώ ανάλογα με την κλάση CentralServer / StubCentralService.
        centralServer = CentralServer.start(0, new StubCentralService(false), FLOORS);
        int centralPort = centralServer.getAddress().getPort();

        centralClient = new CentralClient("http://localhost:" + centralPort);
        elevatorClient = new ElevatorClient("http://localhost:" + elevatorPort);
    }

    @AfterEach
    void tearDown() {
        if (centralServer != null) {
            centralServer.stop(0);
        }
        if (elevatorServer != null) {
            elevatorServer.stop(0);
        }
    }

    // 1. requestElevator(3, 7) -> "A"
    @Test
    void requestElevatorValidFloorsReturnsAssignedElevator() throws Exception {
        String assigned = centralClient.requestElevator(3, 7);
        assertEquals(ELEVATOR_ID, assigned);
    }

    // 2. requestElevator(3, 3) -> ApiException με status() 400
    @Test
    void requestElevatorSameFloorThrows400() {
        ApiException ex = assertThrows(
                ApiException.class,
                () -> centralClient.requestElevator(3, 3)
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.status());
    }

    // 3. Με StubCentralService(true) -> ApiException 503, με μήνυμα "No elevator available"
    @Test
    void requestElevatorWhenNoneAvailableThrows503() throws IOException {
        if (centralServer != null) {
            centralServer.stop(0);
        }
        centralServer = CentralServer.start(0, new StubCentralService(true), FLOORS);
        int port = centralServer.getAddress().getPort();
        CentralClient clientWithUnavailable = new CentralClient("http://localhost:" + port);

        ApiException ex = assertThrows(
                ApiException.class,
                () -> clientWithUnavailable.requestElevator(3, 7)
        );
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.status());
        assertEquals("No elevator available", ex.getMessage());
    }

    // 4. CentralClient προς θύρα όπου δεν ακούει κανείς -> IOException
    @Test
    void centralClientToClosedPortThrowsIoException() throws IOException {
        HttpServer tempServer = HttpServer.create(new InetSocketAddress(0), 0);
        int closedPort = tempServer.getAddress().getPort();
        tempServer.stop(0);

        CentralClient unreachableClient = new CentralClient("http://localhost:" + closedPort);

        assertThrows(
                IOException.class,
                () -> unreachableClient.requestElevator(3, 7)
        );
    }

    // 5. ElevatorClient.status() -> το σωστό elevatorId
    @Test
    void elevatorClientStatusReturnsExpectedElevatorId() throws Exception {
        CommandResponse status = elevatorClient.status();
        assertEquals(ELEVATOR_ID, status.getElevatorId());
    }

    // 6. sendCommand(3, 7) -> το nextStops περιέχει το 3 και το 7
    @Test
    void elevatorClientSendCommandAddsPickupAndDestinationToNextStops() throws Exception {
        CommandResponse response = elevatorClient.sendCommand(3, 7);
        assertTrue(response.getNextStops().contains(3));
        assertTrue(response.getNextStops().contains(7));
    }

    // 7. Ανελκυστήρας σε συντήρηση -> ApiException 409
    @Test
    void elevatorClientSendCommandInMaintenanceThrows409() {
        elevatorController.setMaintenance(true);

        ApiException ex = assertThrows(
                ApiException.class,
                () -> elevatorClient.sendCommand(3, 7)
        );
        assertEquals(HttpStatus.CONFLICT, ex.status());
    }
}

