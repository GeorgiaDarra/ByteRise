package com.byterise.elevator;

import com.byterise.common.CommandResponse;
import com.byterise.common.TelemetryResponse;

public interface ElevatorController {

    CommandResponse status();

    CommandResponse addCommand(int callId, int pickupFloor, int destinationFloor) throws ElevatorFullException, ElevatorOutOfServiceException;

    TelemetryResponse telemetry();
}
