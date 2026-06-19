package edu.rutmiit.demo.matchmakingapicontract.dto.room;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на создание новой комнаты (лобби)")
public record CreateRoomRequest(

        @Schema(description = "ID создателя комнаты", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        Long creatorId,

        @Schema(description = "Название комнаты", example = "Ranked Lobby #1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Название комнаты не может быть пустым")
        @Size(max = 50, message = "Название не может превышать 50 символов")
        String name
) {}
