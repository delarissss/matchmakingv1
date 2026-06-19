package edu.rutmiit.demo.matchmakingapicontract.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Стандартный ответ об ошибке (RFC 7807 Problem Details)")
public record ErrorResponse(
        @Schema(description = "HTTP статус-код", example = "404") int status,
        @Schema(description = "URI-идентификатор типа ошибки", example = "https://api.matchmaking.com/problems/resource-not-found") String type,
        @Schema(description = "Краткое название ошибки", example = "Ресурс не найден") String title,
        @Schema(description = "Детальное описание", example = "Игрок с id=42 не существует") String detail,
        @Schema(description = "URI запроса", example = "/api/players/42") String instance,
        @Schema(description = "Время возникновения (UTC)", example = "2026-03-03T10:15:30Z") Instant timestamp,
        @Schema(description = "Ошибки валидации полей") List<FieldError> fieldErrors
) {
    @Schema(description = "Ошибка валидации поля")
    public record FieldError(
            @Schema(description = "Имя поля", example = "playerTag") String field,
            @Schema(description = "Отклоненное значение", example = "Bad#Tag") Object rejectedValue,
            @Schema(description = "Сообщение об ошибке", example = "Некорректный формат тега") String message
    ) {}
}
