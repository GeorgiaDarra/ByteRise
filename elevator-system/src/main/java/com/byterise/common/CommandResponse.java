package com.byterise.common;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CommandResponse{
    private final String elevatorId;
    private final ElevatorState elevatorState;
    private final int currentFloor;
    private final List<Integer> nextStops;
    private final int passengers;
    private final int capacity;

    @JsonCreator
    public CommandResponse(@JsonProperty("elevatorId") String elevatorId,@JsonProperty("elevatorState") ElevatorState elevatorState , @JsonProperty("currentFloor") int currentFloor,
    @JsonProperty("nextStops") List<Integer> nextStops, @JsonProperty("passengers") int passengers , @JsonProperty ("capacity") int capacity){
        this.elevatorId=elevatorId;
        this.elevatorState=elevatorState;
        this.currentFloor=currentFloor;
        this.nextStops=nextStops;
        this.passengers=passengers;
        this.capacity=capacity;
    }
    public String getElevatorId(){
        return elevatorId;
    }
    public ElevatorState getElevatorState(){
        return elevatorState;
    }
    public int getCurrentFloor(){
        return currentFloor;
    }
    public List<Integer> getNextStops(){
        return nextStops;
    }
    public int getPassengers(){
        return passengers;
    }
    public int getCapacity(){
        return capacity;
    }
}