package com.byterise.elevator;

import com.byterise.common.CommandResponse;
import com.byterise.common.ElevatorState;
import com.byterise.common.TelemetryResponse;

import java.util.ArrayList;
import java.util.List;

public class StubElevatorController implements ElevatorController {

    private String elevatorId;
    private ElevatorState elevatorState;
    private int currentFloor;
    private List<Integer> nextStops;
    private int passengers;
    private int capacity;

    public StubElevatorController(String elevatorId, int capacity) {
        this.elevatorId = elevatorId;
        this.capacity = capacity;
        this.elevatorState = ElevatorState.IDLE;
        this.currentFloor = 0;
        this.nextStops = new ArrayList<>();
        this.passengers = 0;
    }

    public void setMaintenance(boolean maintenance) {
        if (maintenance) {
            this.elevatorState = ElevatorState.MAINTENANCE;
        } else if (this.elevatorState == ElevatorState.MAINTENANCE) {
            if (this.nextStops.isEmpty()) {
                this.elevatorState = ElevatorState.IDLE;
            } else {
                this.elevatorState = ElevatorState.MOVING;
            }
        }
    }

    @Override
    public CommandResponse status() {
        return buildStatusResponse();
    }

    @Override
    public CommandResponse addCommand(int callId, int pickupFloor, int destinationFloor) throws ElevatorFullException, ElevatorOutOfServiceException {
        if (this.elevatorState == ElevatorState.MAINTENANCE) {
            throw new ElevatorOutOfServiceException(
                    "Elevator " + elevatorId + " is out of service (in MAINTENANCE)"
            );
        }

        if (this.passengers >= this.capacity) {
            throw new ElevatorFullException(
                    "Elevator " + elevatorId + " is full (" + passengers + "/" + capacity + ")"
            );
        }

        if (!this.nextStops.contains(pickupFloor)) {
            this.nextStops.add(pickupFloor);
        }
        if (!this.nextStops.contains(destinationFloor)) {
            this.nextStops.add(destinationFloor);
        }

        this.elevatorState = ElevatorState.MOVING;

        return buildStatusResponse();
    }

    private CommandResponse buildStatusResponse() {
        return new CommandResponse(
                elevatorId,
                elevatorState,
                currentFloor,
                List.copyOf(nextStops),
                passengers,
                capacity
        );
    }

    @Override
    public TelemetryResponse telemetry() {
        String doors = (this.elevatorState == ElevatorState.DOORS_OPEN)
            ? "OPEN"
            : "CLOSED";

        return new TelemetryResponse(
            doors,
            "REGULAR",
            0.0
         );
    }   
}
