package com.byterise.common;

import com.fasterxml.jackson.annotation.JsonCreator;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CommandRequest{
    private final int pickupFloor;
    private final int destinationFloor;

    @JsonCreator
    public CommandRequest(@JsonProperty ("pickupFloor") int pickupFloor , @JsonProperty ("destinationFloor") int destinationFloor){
        this.pickupFloor=pickupFloor;
        this.destinationFloor=destinationFloor;
    }

    public int getPickupFloor(){
        return pickupFloor;
    }

    public int getDestinationFloor(){
        return destinationFloor;
    }
}