package com.byterise.elevator;

import com.byterise.common.CommandResponse;

public interface ElevatorController {

    CommandResponse status();

    CommandResponse addCommand(int callId, int pickupFloor, int destinationFloor) throws ElevatorFullException, ElevatorOutOfServiceException;
}
