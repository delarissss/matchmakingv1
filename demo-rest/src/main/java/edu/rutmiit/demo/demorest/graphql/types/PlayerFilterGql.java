package edu.rutmiit.demo.demorest.graphql.types;

import edu.rutmiit.demo.matchmakingapicontract.enums.PlayerStatus;

public record PlayerFilterGql(
        String region,
        PlayerStatus status,
        String usernameSearch
) {}