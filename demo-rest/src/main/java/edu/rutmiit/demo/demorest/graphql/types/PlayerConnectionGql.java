package edu.rutmiit.demo.demorest.graphql.types;

import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerResponse;
import java.util.List;

public record PlayerConnectionGql(
        List<PlayerResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}