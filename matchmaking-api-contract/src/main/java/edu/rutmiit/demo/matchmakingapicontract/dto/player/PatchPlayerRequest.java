package edu.rutmiit.demo.matchmakingapicontract.dto.player;

import edu.rutmiit.demo.matchmakingapicontract.validator.ValidPlayerTag;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Частичное обновление игрока (PATCH). "
        + "Передайте только те поля, которые нужно изменить. "
        + "Непереданные поля (null) остаются без изменений.")
public record PatchPlayerRequest(
        @Schema(description = "Имя игрока",
                example = "player#123",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @ValidPlayerTag
        String username,

        @Schema(description = "Регион",
                example = "MoscowCentral",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        String region,

        @Schema(description = "Флаг готовности к матчу. "
                + "true = подтвердил готовность, false = отменил, null = не менять",
                example = "true",
                requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        Boolean isReady
) {
}

