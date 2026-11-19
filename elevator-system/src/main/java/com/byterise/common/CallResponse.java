package com.byterise.common;

import com.fasterxml.jackson.annotation.JsonCreator;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CallResponse{
    private final String assignedElevator;
    @JsonCreator
    public CallResponse(@JsonProperty("assignedElevator")String assignedElevator){
        this.assignedElevator=assignedElevator;
    }
    
    public String getAssignedElevator(){
        return assignedElevator;
    }
    
    @Override
    public String toString(){
        return "assigned elevator:" + assignedElevator;
    }

}