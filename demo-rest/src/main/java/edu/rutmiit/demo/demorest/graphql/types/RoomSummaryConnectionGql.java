package edu.rutmiit.demo.demorest.graphql.types;

import edu.rutmiit.demo.matchmakingapicontract.dto.room.RoomSummaryResponse;

import java.util.List;

public record RoomSummaryConnectionGql(
        List<RoomSummaryResponse> content,
        PageInfoGql pageInfo,
        int totalElements
) {}
