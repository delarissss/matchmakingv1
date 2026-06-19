package edu.rutmiit.demo.events;

public sealed interface RoomEvent {

    record Created(
            Long roomId,
            String name,
            Long creatorId,
            String region
    ) implements RoomEvent {}

    record StatusChanged(
            Long roomId,
            String name,
            String oldStatus,
            String newStatus,
            Long creatorId
    ) implements RoomEvent {}

    record Disbanded(
            Long roomId,
            String name,
            Long creatorId,
            int totalPlayers
    ) implements RoomEvent {}

    record MatchStarted(
            Long roomId,
            String name,
            Long creatorId
    ) implements RoomEvent {}

    record Finished(
            Long roomId,
            String name,
            Long creatorId,
            String winningTeam,
            int mmrChange
    ) implements RoomEvent {}
}