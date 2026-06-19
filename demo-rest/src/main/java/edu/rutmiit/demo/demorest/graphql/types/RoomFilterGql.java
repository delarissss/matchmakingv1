package edu.rutmiit.demo.demorest.graphql.types;

import edu.rutmiit.demo.matchmakingapicontract.enums.RoomStatus;

public record RoomFilterGql(
        String region,
        RoomStatus status
) {}