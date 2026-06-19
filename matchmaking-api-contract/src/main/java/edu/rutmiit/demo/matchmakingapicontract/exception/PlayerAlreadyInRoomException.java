package edu.rutmiit.demo.matchmakingapicontract.exception;

public class PlayerAlreadyInRoomException extends RuntimeException {
    public PlayerAlreadyInRoomException(Long playerId, Long roomId) {
        super(String.format("Player with id=%d is already in room %d", playerId, roomId));
    }
}
