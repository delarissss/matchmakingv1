package edu.rutmiit.demo.demorest.graphql.types;

import edu.rutmiit.demo.matchmakingapicontract.enums.TeamType;

public record FinishMatchInputGql(
        String playerId,
        TeamType winningTeam
) {}