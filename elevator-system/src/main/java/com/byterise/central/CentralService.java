package com.byterise.central;
import java.util.List;
import com.byterise.common.CommandResponse;
public interface CentralService{
    String assign(int callId, int fromFloor, int toFloor)
    throws ElevatorUnreachableException, NoElevatorAvailableException;
    List<CommandResponse>elevators() throws ElevatorUnreachableException;
}