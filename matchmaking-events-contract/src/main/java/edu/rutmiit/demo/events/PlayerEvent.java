package edu.rutmiit.demo.events;

public sealed interface PlayerEvent {

    record Joined(
            Long playerId,
            String username,
            Integer rating,
            Long roomId,
            String team
    ) implements PlayerEvent {}

    record Left(
            Long playerId,
            String username,
            Long roomId,
            String reason
    ) implements PlayerEvent {}

    record Enriched(
            Long playerId,
            String username,
            String rankedTier
    ) implements PlayerEvent {}

    record MmrChanged(
            Long playerId,
            String username,
            int oldMmr,
            int newMmr,
            int mmrDelta,
            String reason,
            Long roomId
    ) implements PlayerEvent {}
}