package edu.rutmiit.demo.matchmakingapicontract.exception;

/**
 * Исключение, выбрасываемое при попытке присоединиться к команде (A или B),
 * в которой уже достигнут лимит игроков (5 человек).
 *
 * Обрабатывается GlobalExceptionHandler как HTTP 409 Conflict.
 */
public class TeamFullException extends RuntimeException {

  private final String team;
  private final Long roomId;

  public TeamFullException(String team, Long roomId) {
    super(String.format("Team %s in room %d is full (5/5 players)", team, roomId));
    this.team = team;
    this.roomId = roomId;
  }

  public String getTeam() {
    return team;
  }

  public Long getRoomId() {
    return roomId;
  }
}