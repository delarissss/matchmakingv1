package edu.rutmiit.demo.matchmakingapicontract.exception;

/**
 * Исключение, выбрасываемое при попытке выполнить действие,
 * которое противоречит текущему статусу комнаты (лобби).
 *
 * Примеры сценариев:
 * - Попытка запустить матч в комнате, которая не в статусе READY
 * - Попытка присоединиться к комнате, которая уже IN_MATCH или FINISHED
 * - Попытка подтвердить готовность в уже запущенном матче
 */
public class InvalidRoomStateException extends RuntimeException {

  private final String currentStatus;
  private final String requiredStatus;

  public InvalidRoomStateException(String message) {
    super(message);
    this.currentStatus = null;
    this.requiredStatus = null;
  }
  public InvalidRoomStateException(String action, String currentStatus, String requiredStatus) {
    super(String.format(
            "Cannot %s: room is in state '%s', but required state is '%s'",
            action, currentStatus, requiredStatus
    ));
    this.currentStatus = currentStatus;
    this.requiredStatus = requiredStatus;
  }

  public String getCurrentStatus() {
    return currentStatus;
  }

  public String getRequiredStatus() {
    return requiredStatus;
  }
}