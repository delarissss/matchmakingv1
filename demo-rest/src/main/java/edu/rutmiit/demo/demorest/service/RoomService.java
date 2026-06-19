package edu.rutmiit.demo.demorest.service;

import edu.rutmiit.demo.matchmakingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.*;
import edu.rutmiit.demo.matchmakingapicontract.dto.room.*;
import edu.rutmiit.demo.matchmakingapicontract.enums.PlayerStatus;
import edu.rutmiit.demo.matchmakingapicontract.enums.RoomStatus;
import edu.rutmiit.demo.matchmakingapicontract.enums.TeamType;
import edu.rutmiit.demo.matchmakingapicontract.exception.*;
import edu.rutmiit.demo.demorest.event.PlayerEventPublisher;
import edu.rutmiit.demo.demorest.event.RoomEventPublisher;
import edu.rutmiit.demo.demorest.storage.InMemoryStorage;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Stream;

@Service
public class RoomService {

    private static final int MMR_CHANGE = 25;

    private final InMemoryStorage storage;
    private final PlayerService playerService;
    private final RoomEventPublisher roomEventPublisher;
    private final PlayerEventPublisher playerEventPublisher;

    public RoomService(InMemoryStorage storage,
                       @Lazy PlayerService playerService,
                       RoomEventPublisher roomEventPublisher,
                       PlayerEventPublisher playerEventPublisher) {
        this.storage = storage;
        this.playerService = playerService;
        this.roomEventPublisher = roomEventPublisher;
        this.playerEventPublisher = playerEventPublisher;
    }

    public PagedResponse<RoomSummaryResponse> findAll(String region, RoomStatus status, int page, int size) {
        Stream<RoomResponse> stream = storage.rooms.values().stream()
                .sorted(Comparator.comparingLong(RoomResponse::getId));

        if (region != null && !region.isBlank()) {
            stream = stream.filter(r -> region.equalsIgnoreCase(r.getRegion()));
        }
        if (status != null) {
            stream = stream.filter(r -> status.equals(r.getStatus()));
        }

        List<RoomSummaryResponse> allRooms = stream
                .map(this::toSummary)
                .toList();

        int totalElements = allRooms.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<RoomSummaryResponse> content = (from >= totalElements) ? List.of() : allRooms.subList(from, to);

        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public RoomResponse findById(Long id) {
        return Optional.ofNullable(storage.rooms.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
    }

    public RoomResponse createRoom(CreateRoomRequest request) {
        PlayerResponse creator = playerService.findById(request.creatorId());
        if (creator.getStatus() != PlayerStatus.ONLINE) {
            throw new InvalidRoomStateException(
                    "create room: player already in another lobby",
                    creator.getStatus().name(),
                    PlayerStatus.ONLINE.name()
            );
        }

        long id = storage.roomSequence.incrementAndGet();
        RoomResponse room = RoomResponse.builder()
                .id(id)
                .name(request.name())
                .creatorId(request.creatorId())
                .region(creator.getRegion())
                .status(RoomStatus.WAITING)
                .currentPlayersCountTeamA(0)
                .currentPlayersCountTeamB(0)
                .readyPlayersCount(0)
                .playersTeamA(new ArrayList<>())
                .playersTeamB(new ArrayList<>())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        storage.rooms.put(id, room);
        JoinRoomRequest joinRequest = new JoinRoomRequest(request.creatorId(), TeamType.A);
        RoomResponse roomWithCreator = joinRoom(id, joinRequest);
        roomEventPublisher.publishCreated(roomWithCreator);
        return joinRoom(id, joinRequest);
    }

    public RoomResponse updateRoom(Long id, UpdateRoomRequest request) {
        RoomResponse existing = findById(id);
        if (existing.getStatus() != RoomStatus.WAITING) {
            throw new InvalidRoomStateException("update room",
                    existing.getStatus().name(), "WAITING");
        }

        if (!request.playerId().equals(existing.getCreatorId())) {
            throw new InvalidRoomStateException(
                    "update room: only the creator can update the room");
        }

        RoomResponse updated = RoomResponse.builder()
                .id(id)
                .name(request.name())
                .creatorId(existing.getCreatorId())
                .region(existing.getRegion())
                .status(existing.getStatus())
                .currentPlayersCountTeamA(existing.getCurrentPlayersCountTeamA())
                .currentPlayersCountTeamB(existing.getCurrentPlayersCountTeamB())
                .readyPlayersCount(existing.getReadyPlayersCount())
                .playersTeamA(existing.getPlayersTeamA())
                .playersTeamB(existing.getPlayersTeamB())
                .createdAt(existing.getCreatedAt())
                .updatedAt(OffsetDateTime.now())
                .build();

        storage.rooms.put(id, updated);
        return updated;
    }

    public RoomResponse patchRoom(Long id, PatchRoomRequest request) {
        RoomResponse existing = findById(id);
        if (existing.getStatus() != RoomStatus.WAITING) {
            throw new InvalidRoomStateException("patch room",
                    existing.getStatus().name(), "WAITING");
        }
        if (!request.playerId().equals(existing.getCreatorId())) {
            throw new InvalidRoomStateException(
                    "patch room: only the creator can patch the room");
        }
        String newName = request.name() != null ? request.name() : existing.getName();
        RoomResponse updated = RoomResponse.builder()
                .id(id)
                .name(newName)
                .creatorId(existing.getCreatorId())
                .region(existing.getRegion())
                .status(existing.getStatus())
                .currentPlayersCountTeamA(existing.getCurrentPlayersCountTeamA())
                .currentPlayersCountTeamB(existing.getCurrentPlayersCountTeamB())
                .readyPlayersCount(existing.getReadyPlayersCount())
                .playersTeamA(existing.getPlayersTeamA())
                .playersTeamB(existing.getPlayersTeamB())
                .createdAt(existing.getCreatedAt())
                .updatedAt(OffsetDateTime.now())
                .build();

        storage.rooms.put(id, updated);
        return updated;
    }

    public void deleteRoom(Long id) {
        RoomResponse removedRoom = storage.rooms.remove(id);
        if (removedRoom == null) {
            throw new ResourceNotFoundException("Room", id);
        }
        RoomResponse finalRoom = RoomResponse.builder()
                .id(removedRoom.getId())
                .name(removedRoom.getName())
                .creatorId(removedRoom.getCreatorId())
                .region(removedRoom.getRegion())
                .status(RoomStatus.FINISHED)
                .currentPlayersCountTeamA(removedRoom.getCurrentPlayersCountTeamA())
                .currentPlayersCountTeamB(removedRoom.getCurrentPlayersCountTeamB())
                .readyPlayersCount(removedRoom.getReadyPlayersCount())
                .playersTeamA(removedRoom.getPlayersTeamA())
                .playersTeamB(removedRoom.getPlayersTeamB())
                .createdAt(removedRoom.getCreatedAt())
                .updatedAt(OffsetDateTime.now())
                .build();

        List<Long> allPlayerIds = getAllPlayerIds(removedRoom);
        int totalPlayers = allPlayerIds.size();
        for (Long playerId : allPlayerIds) {
            playerService.updateStatus(playerId, PlayerStatus.ONLINE);
            storage.readyFlags.remove(playerId);
            storage.playerToRoom.remove(playerId);
            PlayerResponse player = playerService.findById(playerId);
            playerEventPublisher.publishLeft(player, id, "ROOM_DISBANDED");
        }
        roomEventPublisher.publishDisbanded(finalRoom, totalPlayers);
    }

    public RoomResponse joinRoom(Long roomId, JoinRoomRequest request) {
        PlayerResponse player = playerService.findById(request.playerId());
        if (player.getStatus() != PlayerStatus.ONLINE) {
            throw new InvalidRoomStateException(
                    "join room",
                    player.getStatus().name(),
                    PlayerStatus.ONLINE.name()
            );
        }

        RoomResponse result = storage.rooms.compute(roomId, (id, room) -> {
            if (room == null) {
                throw new ResourceNotFoundException("Room", roomId);
            }
            if (room.getStatus() != RoomStatus.WAITING) {
                throw new InvalidRoomStateException("join room",
                        room.getStatus().name(), "WAITING");
            }
            if (isPlayerInRoom(room, request.playerId())) {
                throw new PlayerAlreadyInRoomException(request.playerId(), roomId);
            }
            int totalPlayers = room.getPlayersTeamA().size() + room.getPlayersTeamB().size();
            if (totalPlayers >= 10) {
                throw new RoomFullException(roomId);
            }
            if (request.team() == TeamType.A && room.getPlayersTeamA().size() >= 5) {
                throw new TeamFullException("A", roomId);
            }
            if (request.team() == TeamType.B && room.getPlayersTeamB().size() >= 5) {
                throw new TeamFullException("B", roomId);
            }

            PlayerSummaryResponse summary = playerService.toSummary(player);

            List<PlayerSummaryResponse> newTeamA = new ArrayList<>(room.getPlayersTeamA());
            List<PlayerSummaryResponse> newTeamB = new ArrayList<>(room.getPlayersTeamB());

            if (request.team() == TeamType.A) {
                newTeamA.add(summary);
            } else {
                newTeamB.add(summary);
            }

            return RoomResponse.builder()
                    .id(room.getId())
                    .name(room.getName())
                    .creatorId(room.getCreatorId())
                    .region(room.getRegion())
                    .status(room.getStatus())
                    .currentPlayersCountTeamA(newTeamA.size())
                    .currentPlayersCountTeamB(newTeamB.size())
                    .readyPlayersCount(room.getReadyPlayersCount())
                    .playersTeamA(newTeamA)
                    .playersTeamB(newTeamB)
                    .createdAt(room.getCreatedAt())
                    .updatedAt(OffsetDateTime.now())
                    .build();
        });
        storage.playerToRoom.put(request.playerId(), roomId);
        storage.readyFlags.put(request.playerId(), false); // инициализация флага
        playerService.updateStatus(player.getId(), PlayerStatus.IN_ROOM);

        playerEventPublisher.publishJoined(player, roomId, request.team().name());
        recalculateRoomMetrics(roomId);

        return findById(roomId);
    }

    public void leaveRoom(Long roomId, LeaveRoomRequest request) {
        PlayerResponse player = playerService.findById(request.playerId());

        RoomResponse current = storage.rooms.get(roomId);

        if (current == null) {
            throw new ResourceNotFoundException("Room", roomId);
        }

        if (current.getStatus() == RoomStatus.IN_MATCH || current.getStatus() == RoomStatus.FINISHED) {
            throw new InvalidRoomStateException(
                    "leave room",
                    current.getStatus().name(),
                    "WAITING or READY"
            );
        }

        if (!isPlayerInRoom(current, request.playerId())) {
            throw new InvalidRoomStateException("leave room: player not in this room");
        }
        if (request.playerId().equals(current.getCreatorId())) {
            deleteRoom(roomId);
            return;
        }

        storage.rooms.compute(roomId, (id, room) -> {
            if (room == null) return null;

            List<PlayerSummaryResponse> newTeamA = new ArrayList<>(room.getPlayersTeamA());
            List<PlayerSummaryResponse> newTeamB = new ArrayList<>(room.getPlayersTeamB());

            newTeamA.removeIf(p -> p.getId().equals(request.playerId()));
            newTeamB.removeIf(p -> p.getId().equals(request.playerId()));

            return RoomResponse.builder()
                    .id(room.getId())
                    .name(room.getName())
                    .creatorId(room.getCreatorId())
                    .region(room.getRegion())
                    .status(room.getStatus())
                    .currentPlayersCountTeamA(newTeamA.size())
                    .currentPlayersCountTeamB(newTeamB.size())
                    .readyPlayersCount(room.getReadyPlayersCount())
                    .playersTeamA(newTeamA)
                    .playersTeamB(newTeamB)
                    .createdAt(room.getCreatedAt())
                    .updatedAt(OffsetDateTime.now())
                    .build();
        });

        playerService.updateStatus(player.getId(), PlayerStatus.ONLINE);
        storage.readyFlags.remove(player.getId());
        storage.playerToRoom.remove(player.getId());

        playerEventPublisher.publishLeft(player, roomId, "LEFT");
        recalculateRoomMetrics(roomId);
    }

    public RoomResponse startMatch(Long roomId, StartMatchRequest request) {
        RoomResponse result = storage.rooms.compute(roomId, (id, room) -> {
            if (room == null) {
                throw new ResourceNotFoundException("Room", roomId);
            }
            if (!request.playerId().equals(room.getCreatorId())) {
                throw new InvalidRoomStateException(
                        "start match: only creator can start the match");
            }
            if (room.getStatus() != RoomStatus.READY) {
                throw new InvalidRoomStateException("start match",
                        room.getStatus().name(), "READY");
            }

            int totalPlayers = room.getPlayersTeamA().size() + room.getPlayersTeamB().size();
            if (totalPlayers != 10 || room.getReadyPlayersCount() != 10) {
                throw new InvalidRoomStateException(
                        "start match: not all players are ready (need 10/10)");
            }

            return RoomResponse.builder()
                    .id(room.getId())
                    .name(room.getName())
                    .creatorId(room.getCreatorId())
                    .region(room.getRegion())
                    .status(RoomStatus.IN_MATCH)
                    .currentPlayersCountTeamA(room.getCurrentPlayersCountTeamA())
                    .currentPlayersCountTeamB(room.getCurrentPlayersCountTeamB())
                    .readyPlayersCount(room.getReadyPlayersCount())
                    .playersTeamA(room.getPlayersTeamA())
                    .playersTeamB(room.getPlayersTeamB())
                    .createdAt(room.getCreatedAt())
                    .updatedAt(OffsetDateTime.now())
                    .build();
        });

        List<Long> allPlayerIds = getAllPlayerIds(result);
        playerService.updateStatusBatch(allPlayerIds, PlayerStatus.IN_MATCH);
        roomEventPublisher.publishMatchStarted(result);

        return result;
    }

    public void recalculateRoomMetrics(Long roomId) {
        storage.rooms.compute(roomId, (id, room) -> {
            if (room == null) return null;

            if (room.getStatus() != RoomStatus.WAITING
                    && room.getStatus() != RoomStatus.READY) {
                return room;
            }

            List<Long> allPlayerIds = getAllPlayerIds(room);
            int readyCount = (int) allPlayerIds.stream()
                    .filter(pid -> storage.readyFlags.getOrDefault(pid, false))
                    .count();

            RoomStatus oldStatus = room.getStatus();
            RoomStatus newStatus = oldStatus;

            if (oldStatus == RoomStatus.WAITING && readyCount == allPlayerIds.size() && allPlayerIds.size() == 10) {
                newStatus = RoomStatus.READY;
            } else if (oldStatus == RoomStatus.READY && readyCount < 10) {
                newStatus = RoomStatus.WAITING;
            }
            if (readyCount == room.getReadyPlayersCount() && newStatus == oldStatus) {
                return room;
            }

            RoomResponse updated = RoomResponse.builder()
                    .id(room.getId())
                    .name(room.getName())
                    .creatorId(room.getCreatorId())
                    .region(room.getRegion())
                    .status(newStatus)
                    .currentPlayersCountTeamA(room.getPlayersTeamA().size())
                    .currentPlayersCountTeamB(room.getPlayersTeamB().size())
                    .readyPlayersCount(readyCount)
                    .playersTeamA(room.getPlayersTeamA())
                    .playersTeamB(room.getPlayersTeamB())
                    .createdAt(room.getCreatedAt())
                    .updatedAt(OffsetDateTime.now())
                    .build();

            if (newStatus != oldStatus) {
                roomEventPublisher.publishStatusChanged(updated, oldStatus.name(), newStatus.name());
            }

            return updated;
        });
    }

    private boolean isPlayerInRoom(RoomResponse room, Long playerId) {
        boolean inTeamA = room.getPlayersTeamA() != null &&
                room.getPlayersTeamA().stream()
                        .anyMatch(p -> p.getId().equals(playerId));
        if (inTeamA) return true;

        return room.getPlayersTeamB() != null &&
                room.getPlayersTeamB().stream()
                        .anyMatch(p -> p.getId().equals(playerId));
    }

    private List<Long> getAllPlayerIds(RoomResponse room) {
        return Stream.concat(
                        room.getPlayersTeamA() != null
                                ? room.getPlayersTeamA().stream() : Stream.empty(),
                        room.getPlayersTeamB() != null
                                ? room.getPlayersTeamB().stream() : Stream.empty()
                )
                .map(PlayerSummaryResponse::getId)
                .toList();
    }

    private RoomSummaryResponse toSummary(RoomResponse room) {
        return RoomSummaryResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .region(room.getRegion())
                .status(room.getStatus())
                .currentPlayersCountTeamA(room.getCurrentPlayersCountTeamA())
                .currentPlayersCountTeamB(room.getCurrentPlayersCountTeamB())
                .currentPlayers(
                        room.getCurrentPlayersCountTeamA() + room.getCurrentPlayersCountTeamB()
                )
                .build();
    }
    public RoomResponse finishMatch(Long roomId, FinishMatchRequest request) {
        RoomResponse result = storage.rooms.compute(roomId, (id, room) -> {
            if (room == null) {
                throw new ResourceNotFoundException("Room", roomId);
            }
            if (!request.playerId().equals(room.getCreatorId())) {
                throw new InvalidRoomStateException(
                        "finish match: only creator can finish the match");
            }
            if (room.getStatus() != RoomStatus.IN_MATCH) {
                throw new InvalidRoomStateException(
                        "finish match",
                        room.getStatus().name(),
                        "IN_MATCH");
            }

            return RoomResponse.builder()
                    .id(room.getId())
                    .name(room.getName())
                    .creatorId(room.getCreatorId())
                    .region(room.getRegion())
                    .status(RoomStatus.FINISHED)
                    .currentPlayersCountTeamA(room.getCurrentPlayersCountTeamA())
                    .currentPlayersCountTeamB(room.getCurrentPlayersCountTeamB())
                    .readyPlayersCount(room.getReadyPlayersCount())
                    .playersTeamA(room.getPlayersTeamA())
                    .playersTeamB(room.getPlayersTeamB())
                    .createdAt(room.getCreatedAt())
                    .updatedAt(OffsetDateTime.now())
                    .build();
        });

        String winningTeamName = request.winningTeam().name();
        updateMmrForTeam(result.getPlayersTeamA(),
                request.winningTeam() == TeamType.A ? MMR_CHANGE : -MMR_CHANGE, roomId);
        updateMmrForTeam(result.getPlayersTeamB(),
                request.winningTeam() == TeamType.B ? MMR_CHANGE : -MMR_CHANGE, roomId);

        List<Long> allPlayerIds = getAllPlayerIds(result);
        playerService.updateStatusBatch(allPlayerIds, PlayerStatus.ONLINE);

        for (Long playerId : allPlayerIds) {
            storage.readyFlags.remove(playerId);
            storage.playerToRoom.remove(playerId);
        }

        roomEventPublisher.publishFinished(result, winningTeamName, MMR_CHANGE);

        return result;
    }
    private void updateMmrForTeam(List<PlayerSummaryResponse> team, int mmrChange, Long roomId) {
        if (team == null) return;
        String reason = mmrChange > 0 ? "VICTORY" : "DEFEAT";

        for (PlayerSummaryResponse summary : team) {
            int oldMmr = summary.getRating();
            playerService.updateMmr(summary.getId(), mmrChange);
            PlayerResponse updatedPlayer = playerService.findById(summary.getId());
            playerEventPublisher.publishMmrChanged(
                    updatedPlayer, oldMmr, mmrChange, reason, roomId);
        }
    }
}