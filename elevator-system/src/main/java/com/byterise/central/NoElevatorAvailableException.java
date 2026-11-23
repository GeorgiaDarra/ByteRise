package com.byterise.central;

public class NoElevatorAvailableException extends Exception{
    public NoElevatorAvailableException(String msg){
        super(msg);
    }
}