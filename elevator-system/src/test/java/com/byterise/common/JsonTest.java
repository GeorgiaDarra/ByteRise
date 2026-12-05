package com.byterise.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import java.util.List;
import org.junit.jupiter.api.Test;

public class JsonTest{

    @Test
    public void callRequestToJsonContainsFields() {
        String json = Json.toJson(new CallRequest(3, 7));

        assertTrue(json.contains("\"fromFloor\":3"));
        assertTrue(json.contains("\"toFloor\":7"));
    }

    @Test
    public void CommandResposnetoJSONandBack(){
        CommandResponse obj1 = new CommandResponse("B", ElevatorState.MOVING, 4, List.of(7, 12), 3, 10 );
        String json = Json.toJson(obj1);
        CommandResponse obj2 = Json.fromJson(json, CommandResponse.class);
        assertEquals(obj1.getElevatorId(), obj2.getElevatorId());
        assertEquals(obj1.getElevatorState(), obj2.getElevatorState());
        assertEquals(obj1.getCurrentFloor(), obj2.getCurrentFloor());
        assertEquals(obj1.getNextStops(), obj2.getNextStops());
        assertEquals(obj1.getPassengers(), obj2.getPassengers());
        assertEquals(obj1.getCapacity(), obj2.getCapacity());
    }

    @Test
    public void enumIsCorrect(){
        assertEquals("\"MOVING\"", Json.toJson(ElevatorState.MOVING));
    }

    @Test
    public void invalidJsonThrowsIllegalArgumentException() {
        try {
            Json.fromJson("lathos", CallRequest.class);
            fail("Αναμενόταν IllegalArgumentException για άκυρο JSON");
        } catch (IllegalArgumentException e) {
        }
    }

    @Test
    public void missingFieldThrowsIllegalArgumentException() {
        try {
            Json.fromJson("{\"fromFloor\":3}", CallRequest.class);
            fail("Αναμενόταν IllegalArgumentException επειδή λείπει το toFloor");
        } catch (IllegalArgumentException e) {
            // σωστό αποτέλεσμα
        }
    }
    
@Test
    public void callResponseToJSONandBack() {
        CallResponse obj1 = new CallResponse(1, "A");
        String json = Json.toJson(obj1);
        CallResponse obj2 = Json.fromJson(json, CallResponse.class);
        assertEquals(obj1.getAssignedElevator(), obj2.getAssignedElevator());
    }
}