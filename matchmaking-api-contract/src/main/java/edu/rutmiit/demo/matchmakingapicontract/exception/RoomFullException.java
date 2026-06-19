package edu.rutmiit.demo.matchmakingapicontract.exception;

public class RoomFullException extends RuntimeException {
    public RoomFullException(Long roomId) {
        super(String.format("Room with id=%d is full (10/10 players)", roomId));
    }
}
