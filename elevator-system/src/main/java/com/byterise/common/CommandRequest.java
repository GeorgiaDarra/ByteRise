package com.byterise.common;

import com.fasterxml.jackson.annotation.JsonCreator;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CommandRequest{
    private final int callId;
    private final int pickupFloor;
    private final int destinationFloor;

    @JsonCreator
    public CommandRequest(@JsonProperty("callId") int callId,@JsonProperty ("pickupFloor") int pickupFloor , @JsonProperty ("destinationFloor") int destinationFloor){
        this.callId = callId;
        this.pickupFloor=pickupFloor;
        this.destinationFloor=destinationFloor;
    }
    public int getCallId() {
        return callId;
    }

    public int getPickupFloor(){
        return pickupFloor;
    }

    public int getDestinationFloor(){
        return destinationFloor;
    }
}