package com.byterise.common;

public enum ErrorCode{
     INVALID_REQUEST(HttpStatus.BAD_REQUEST,"άκυρο JSON, πεδίο που λείπει, λάθος μέθοδος HTTP"),
    FLOOR_OUT_OF_RANGE(HttpStatus.BAD_REQUEST,"όροφος εκτός ορίων"),
    SAME_FLOOR(HttpStatus.BAD_REQUEST,"ίδιος όροφος αφετηρίας και προορισμού"),
    COMMAND_REJECTED(HttpStatus.CONFLICT, "ο ανελκυστήρας δν δέχεται εντολή"),
    ELEVATOR_UNREACHABLE(HttpStatus.BAD_GATEWAY, "κάποιος ανελκυστήρας δεν απάντησε"),
    NO_ELEVATOR_AVAILABLE(HttpStatus.SERVICE_UNAVAILABLE,"δεν υπάρχει διαθέσιμος ανελκυστήρας");
    private final int status;
    private final String description;
    ErrorCode(int status, String description){
        this.status = status;
        this.description = description;
    }
    public int getStatus(){
        return status;
    }
    public String getDescription(){
        return description;
    }
}