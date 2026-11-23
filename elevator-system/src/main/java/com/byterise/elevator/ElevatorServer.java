package com.byterise.elevator;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class ElevatorServer {

    private static final int BASE_PORT = 8001;

    public static int portFor(char elevatorId) {
        if (elevatorId < 'A' || elevatorId > 'T') {
            throw new IllegalArgumentException("Invalid elevator id: " + elevatorId + ". Expected A-T.");
        }
        return BASE_PORT + (elevatorId - 'A');
    }

    public static HttpServer start(int port, ElevatorController controller, int floors) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/status", new StatusHandler(controller));
        server.createContext("/api/commands", new CommandsHandler(controller, floors));
        server.setExecutor(null);
        server.start();
        return server;
    }
}
