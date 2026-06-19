package edu.rutmiit.demo.matchmakingapicontract.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Статус игрока в системе подбора матчей")
public enum PlayerStatus {
    ONLINE,
    IN_ROOM,
    IN_MATCH,
    OFFLINE;

    public boolean isAvailable() {
        return this == ONLINE;
    }

    public boolean canJoinRoom() {
        return this == ONLINE;
    }

    public boolean isInGameSession() {
        return this == IN_ROOM || this == IN_MATCH;
    }
}
