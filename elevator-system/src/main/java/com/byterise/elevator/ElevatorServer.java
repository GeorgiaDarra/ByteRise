package com.byterise.elevator;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class ElevatorServer {

    private static final int BASE_PORT = 8001;
    private static final int DEFAULT_FLOORS = 10;
    private static final int DEFAULT_CAPACITY = 10;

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

    public static void main(String[] args) throws IOException {
        String evaluatorUrl = null;
        List<String> position = new ArrayList<>();
        for (String arg : args) {
            if(arg.startsWith("--evaluator=")){
                evaluatorUrl = arg.substring("--evaluator=".length());
            } else {
                position.add(arg);
            }
        }
        args.position.toArray[new String(0)];
        EventClient evclient = new EventClient(evaluatorUrl);
        System.out.println("Events: " + (evaluatorUrl !=null ? "active" : "inactive"));
        if (args.length < 1 || args[0] == null || args[0].isBlank()) {
            throw new IllegalArgumentException("Elevator id is required as first argument.");
        }

        char elevatorId = args[0].charAt(0);
        int floors = DEFAULT_FLOORS;

        if (args.length >= 2 && args[1] != null && !args[1].isBlank()) {
            floors = Integer.parseInt(args[1]);
        }

        int port = portFor(elevatorId);
        ElevatorController controller = new StubElevatorController(String.valueOf(elevatorId), DEFAULT_CAPACITY);
        start(port, controller, floors);
    }
}
