package com.byterise.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CallResponse {
    private final int callId;
    private final String assignedElevator;

    @JsonCreator
    public CallResponse(
            @JsonProperty("callId") int callId,
            @JsonProperty("assignedElevator") String assignedElevator) {
        this.callId = callId;
        this.assignedElevator = assignedElevator;
    }

    public int getCallId() {
        return callId;
    }

    public String getAssignedElevator() {
        return assignedElevator;
    }

    @Override
    public String toString() {
        return "callId:" + callId + ", assigned elevator:" + assignedElevator;
    }
}
