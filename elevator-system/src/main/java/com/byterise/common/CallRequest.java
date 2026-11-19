package com.byterise.common;

import com.fasterxml.jackson.annotation.JsonCreator;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CallRequest {
    private final int fromFloor;
    private final int toFloor;
    @JsonCreator
    public CallRequest(@JsonProperty("fromFloor") int from,@JsonProperty("toFloor") int to) {
        fromFloor=from;
        toFloor=to;
    }

    public int getFromFloor() {
        return fromFloor;
    }

    public int getToFloor() {
        return toFloor;
    }

    @Override
    public String toString() {
        return "Call Request:" + " " + "From Floor:" + fromFloor + " " + "To Floor:" + toFloor;
    }  
}