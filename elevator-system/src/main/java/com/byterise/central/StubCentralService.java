package com.byterise.central;
import java.util.List;
import com.byterise.common.CommandResponse;
import com.byterise.common.ElevatorState;
public class StubCentralService implements CentralService{
    private final boolean empty;
    public StubCentralService(boolean empty){
        this.empty = empty;
    }

    @Override
    public String assign(int callId, int fromFloor,int toFloor) throws NoElevatorAvailableException{
        if(empty == true){
            throw new NoElevatorAvailableException("No elevator available");
        }else {
            return "A";
        }
    }

    @Override
    public List<CommandResponse> elevators(){
        if(empty == true){
            return List.of();
        }else{
            return List.of(new CommandResponse("A", ElevatorState.IDLE, 0, List.of(), 0, 10), 
            new CommandResponse("B", ElevatorState.MOVING, 4, List.of(7), 0, 10));
        }
    }
}
