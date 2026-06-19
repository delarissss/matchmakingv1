package edu.rutmiit.demo.matchmakingapicontract.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Статус комнаты (лобби)")
public enum RoomStatus {

    WAITING,      // комната создана, идёт набор игроков
    READY,        // все игроки готовы, можно начинать матч
    IN_MATCH,     // матч уже идёт
    FINISHED      // матч завершён, комната не активна
}