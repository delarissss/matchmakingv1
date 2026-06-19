package edu.rutmiit.demo.matchmakingapicontract.endpoints;

import edu.rutmiit.demo.matchmakingapicontract.config.MatchmakingApiConfig;
import edu.rutmiit.demo.matchmakingapicontract.dto.*;
import edu.rutmiit.demo.matchmakingapicontract.dto.room.*;
import edu.rutmiit.demo.matchmakingapicontract.enums.RoomStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Tag(name = "Rooms", description = "Управление комнатами")
@RequestMapping(
        value = "/api/rooms",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface RoomApi {
    @Operation(
            summary = "Список комнат",
            description = """
                Возвращает постраничный список всех лобби в усечённом виде (RoomSummaryResponse).
                Поддерживает фильтрацию по region и status.
                """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Постраничный список лобби")
    @GetMapping
    PagedModel<EntityModel<RoomSummaryResponse>> getAllRooms(
            @Parameter(description = "Фильтр по региону", example = "Moscow") @RequestParam(required = false) String region,
            @Parameter(description = "Фильтр по статусу", example = "WAITING") @RequestParam(required = false) RoomStatus status,
            @Parameter(description = "Номер страницы (0..N)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size
    );

    @Operation(
            summary = "Получить комнату по ID",
            description = "Возвращает полное представление лобби со списками игроков обеих команд.",
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Комната найдена")
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<RoomResponse> getRoomById(
            @Parameter(description = "ID комнаты", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Создать комнату",
            description = """
                    Создаёт новое лобби. Создатель автоматически становится первым участником
                    и входит в выбранную команду (A или B). Статус комнаты — WAITING.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "201",
            description = "Комната создана. Location header содержит URI нового ресурса.")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Создатель (игрок) не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<RoomResponse>> createRoom(
            @Valid @RequestBody CreateRoomRequest request
    );

    @Operation(
            summary = "Полное обновление комнаты (PUT)",
            description = """
                    Заменяет все поля комнаты. Для обновления только названия используйте PATCH.
                    Доступно только создателю лобби и только в статусе WAITING.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Комната обновлена")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Комната не в статусе WAITING",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<RoomResponse> updateRoom(
            @Parameter(description = "ID комнаты", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoomRequest request
    );

    @Operation(
            summary = "Частичное обновление комнаты (PATCH)",
            description = """
                    Обновляет только переданные поля (семантика JSON Merge Patch, RFC 7396).
                    Непереданные поля остаются без изменений.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Комната обновлена")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<RoomResponse> patchRoom(
            @Parameter(description = "ID комнаты", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PatchRoomRequest request
    );

    @Operation(
            summary = "Распустить комнату",
            description = """
                    Удаляет лобби и исключает всех игроков (переводит их в статус ONLINE).
                    Публикуется событие RoomDisbandedEvent.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "204", description = "Комната распущена")
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteRoom(
            @Parameter(description = "ID комнаты", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Присоединиться к комнате",
            description = """
                    Игрок входит в лобби, самостоятельно выбирая команду (A или B).
                    Система валидирует: лобби не заполнено (10), выбранная команда не заполнена (5),
                    игрок ещё не в комнате, лобби в статусе WAITING.
                    После входа каскадно пересчитывается readyPlayersCount и статус.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Игрок успешно присоединился")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Комната или игрок не найдены",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409",
            description = "Конфликт: лобби полное / команда полная / игрок уже в комнате / неверный статус лобби",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(value = "/{id}/join", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<RoomResponse> joinRoom(
            @Parameter(description = "ID комнаты", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody JoinRoomRequest request
    );

    @Operation(
            summary = "Покинуть комнату",
            description = """
                    Игрок выходит из лобби. Если выходит создатель — лобби распадается
                    (RoomDisbandedEvent, все игроки → ONLINE). Иначе — каскадный пересчёт
                    readyPlayersCount и возможный сброс READY → WAITING.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Игрок покинул комнату")
    @ApiResponse(responseCode = "204", description = "Лобби распущено (вышел создатель)")
    @ApiResponse(responseCode = "404", description = "Комната или игрок не найдены",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Игрок не в этой комнате / лобби в статусе IN_MATCH",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(value = "/{id}/leave", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<EntityModel<RoomResponse>> leaveRoom(
            @Parameter(description = "ID комнаты", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody LeaveRoomRequest request
    );

    @Operation(
            summary = "Начать матч",
            description = """
                    Создатель лобби инициирует старт матча. Требуется: лобби в статусе READY,
                    все 10 игроков подтвердили готовность. Статус меняется на IN_MATCH,
                    публикуется событие RoomStatusChangedEvent(IN_MATCH).
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Матч начался")
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409",
            description = "Лобби не в статусе READY / не все игроки готовы / вызвал не создатель",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(value = "/{id}/start", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<RoomResponse> startMatch(
            @Parameter(description = "ID комнаты", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody StartMatchRequest request
    );

    @Operation(
            summary = "Завершить матч",
            description = """
                    Создатель лобби завершает матч, указывая победившую команду.
                    Система начисляет MMR: победителям +25, проигравшим -25 (минимум 0).
                    Обновляется matchesPlayed, wins, winRate для всех 10 игроков.
                    Статус лобби меняется на FINISHED.
                    """
    )
    @ApiResponse(responseCode = "200", description = "Матч завершён, MMR начислен")
    @ApiResponse(responseCode = "404", description = "Комната не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409",
            description = "Лобби не в статусе IN_MATCH / вызвал не создатель",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(value = "/{id}/finish", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<RoomResponse> finishMatch(
            @Parameter(description = "ID комнаты", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody FinishMatchRequest request
    );
}