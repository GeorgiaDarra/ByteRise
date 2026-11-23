package com.byterise.central;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class CentralServer{

    private static final int DEFAULT_THYRA = 8080;  
    private static final int DEFAULT_FLOORNUM = 10;
    private static final int MIN_FLOORS = 3;
    private static final int MAX_FLOORS = 200;

    public static HttpServer start(int thyra, CentralService cservice, int floornum) throws IOException{
        HttpServer server = HttpServer.create(new InetSocketAddress(thyra), 0);
        server.createContext("/api/calls", new CallsHandler(cservice, floornum));
        server.createContext("/api/elevators", new ElevatorsHandler(cservice));
        server.start();
        return server;
    }
    public static void main (String[]args) throws IOException{
        int thyra = DEFAULT_THYRA;
        int floornum = DEFAULT_FLOORNUM;
        try {
            if (args.length > 0) {
                thyra = Integer.parseInt(args[0]);
            }
            if (args.length > 1) {
                floornum = Integer.parseInt(args[1]);
            }
        } catch (NumberFormatException e) {
            System.out.println("Σφάλμα: η θύρα και ο αριθμός ορόφων πρέπει να είναι ακέραιοι αριθμοί.");
            return;
        }
         if (floornum < MIN_FLOORS || floornum > MAX_FLOORS) {
            System.out.println("Σφάλμα:εκτός ορίου οροφων");
            return;

    }

    start(thyra, new StubCentralService(false), floornum);
        System.out.println("Ο CentralServer ακούει στη θύρα " + thyra);
}
}