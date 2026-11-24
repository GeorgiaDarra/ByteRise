package com.byterise.ui;

import com.byterise.client.CentralClient;
import com.byterise.common.ApiException;
import java.io.IOException;
import java.util.Scanner;

public class UiMain {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Χρήση: java com.byterise.ui.UiMain <floor> [base_url]");
            return;
        }
        int currentFloor;
        try {
            currentFloor = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("Ο όροφος τησ οθόνης πρέπει να είναι έγκυρος αριθμόςς.");
            return;
        }
        String baseUrl = (args.length >= 2) ? args[1] : "http://localhost:8080";

        CentralClient client = new CentralClient(baseUrl);
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Οθόνη Ορόφου " + currentFloor + " ===");
        System.out.println("Εισάγετε όροφο προορισμού (ή 'q' για έξοδο):");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("q")) {
                System.out.println("Τερματισμός οθόνης ορόφου.");
                break;
            }
            int destinationFloor;
            try {
                destinationFloor = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Μη έγκυρη είσοδος. Παρακαλώ δώστε αριθμό ορόφου ή 'q'.");
                continue;
            }
            try {
                String elevatorLetter = client.requestElevator(currentFloor, destinationFloor);
                System.out.println("Ανατέθηκε ο ανελκυστήρας: " + elevatorLetter);
            } catch (ApiException e) {
                System.out.println("Σφάλμα απο τον server (status " + e.status() + "): " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Το κεντρικό δεν απαντά");
            } catch (InterruptedException e) {
                System.out.println("Η διεργασία διακόπηκε.");
                Thread.currentThread().interrupt();
                break;
            }
        }
        scanner.close();
    }
}