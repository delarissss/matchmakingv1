package edu.rutmiit.demo.matchmakingapicontract.endpoints;

import edu.rutmiit.demo.matchmakingapicontract.config.MatchmakingApiConfig;
import edu.rutmiit.demo.matchmakingapicontract.dto.ErrorResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.*;
import edu.rutmiit.demo.matchmakingapicontract.enums.PlayerStatus;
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

@Tag(name = "Players", description = "Управление игроками")
@RequestMapping(
        value = "/api/players",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface PlayerApi {
    @Operation(
            summary = "Список игроков",
            description = """
                Возвращает постраничный список всех игроков с HATEOAS-ссылками.
                Поддерживает фильтрацию по region, status и поиск по username.
                """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Постраничный список игроков")
    @GetMapping
    PagedModel<EntityModel<PlayerResponse>> getAllPlayers(
            @Parameter(description = "Фильтр по региону", example = "Moscow") @RequestParam(required = false) String region,
            @Parameter(description = "Фильтр по статусу", example = "ONLINE") @RequestParam(required = false) PlayerStatus status,
            @Parameter(description = "Поиск по имени", example = "Pro") @RequestParam(required = false) String usernameSearch,
            @Parameter(description = "Номер страницы (0..N)", example = "0") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Размер страницы", example = "20") @RequestParam(defaultValue = "20") int size
    );

    @Operation(
            summary = "Получить игрока по ID",
            description = "Возвращает полное представление игрока со всеми атрибутами.",
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Игрок найден")
    @ApiResponse(responseCode = "404", description = "Игрок не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<PlayerResponse> getPlayerById(
            @Parameter(description = "ID игрока", required = true, example = "1")
            @PathVariable Long id
    );

    @Operation(
            summary = "Создать игрока",
            description = """
                    Создаёт нового игрока в системе.
                    Имя игрока должно соответствовать формату: name#tag (3-16 символов + 3-5 цифр).
                    Игрок создаётся со статусом ONLINE, рейтингом 1000, без сыгранных матчей.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "201",
            description = "Игрок создан. Location header содержит URI нового ресурса.")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации (некорректный формат тега)",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<PlayerResponse>> createPlayer(
            @Valid @RequestBody CreatePlayerRequest request
    );

    @Operation(
            summary = "Полное обновление игрока (PUT)",
            description = """
                    Заменяет все поля игрока. Для обновления только отдельных полей используйте PATCH.
                    Все обязательные поля должны быть переданы.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Игрок обновлён")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Игрок не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<PlayerResponse> updatePlayer(
            @Parameter(description = "ID игрока", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UpdatePlayerRequest request
    );

    @Operation(
            summary = "Частичное обновление игрока (PATCH)",
            description = """
                    Обновляет только переданные поля (семантика JSON Merge Patch, RFC 7396).
                    Непереданные поля (null) остаются без изменений.
                    
                    Ключевое использование: изменение флага готовности к матчу (isReady).
                    Когда игрок нажимает "Готов" в лобби, клиент отправляет PATCH с {"isReady": true}.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Игрок обновлён")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Игрок не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @PatchMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    EntityModel<PlayerResponse> patchPlayer(
            @Parameter(description = "ID игрока", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PatchPlayerRequest request
    );

    @Operation(
            summary = "Удалить игрока",
            description = """
                    Удаляет игрока из системы.
                    Если игрок находится в лобби, он автоматически покидает его.
                    Публикуется событие PlayerLeftEvent.
                    """,
            security = @SecurityRequirement(name = MatchmakingApiConfig.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "204", description = "Игрок удалён")
    @ApiResponse(responseCode = "404", description = "Игрок не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    ResponseEntity<Void> deletePlayer(
            @Parameter(description = "ID игрока", required = true, example = "1")
            @PathVariable Long id
    );
}
