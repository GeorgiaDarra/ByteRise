package com.byterise.elevator;

import com.byterise.common.CommandResponse;

public interface ElevatorController {

    CommandResponse status();

    CommandResponse addCommand(int pickupFloor, int destinationFloor) throws CommandRejectedException;
}
