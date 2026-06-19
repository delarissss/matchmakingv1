package edu.rutmiit.demo.demorest.service;

import edu.rutmiit.demo.demorest.storage.InMemoryStorage;
import edu.rutmiit.demo.matchmakingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.*;
import edu.rutmiit.demo.matchmakingapicontract.dto.room.LeaveRoomRequest;
import edu.rutmiit.demo.matchmakingapicontract.enums.PlayerStatus;
import edu.rutmiit.demo.matchmakingapicontract.exception.InvalidRoomStateException;
import edu.rutmiit.demo.matchmakingapicontract.exception.ResourceNotFoundException;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Stream;

@Service
public class PlayerService {
    private final InMemoryStorage storage;
    private final RoomService roomService;

    public PlayerService(InMemoryStorage storage,
                         @Lazy RoomService roomService) {
        this.storage = storage;
        this.roomService = roomService;;
    }

    public PagedResponse<PlayerResponse> findAll(String region, PlayerStatus status, String usernameSearch, int page, int size) {
        Stream<PlayerResponse> stream = storage.players.values().stream()
                .sorted(Comparator.comparingLong(PlayerResponse::getId));

        if (region != null && !region.isBlank()) {
            stream = stream.filter(p -> region.equalsIgnoreCase(p.getRegion()));
        }
        if (status != null) {
            stream = stream.filter(p -> status.equals(p.getStatus()));
        }
        if (usernameSearch != null && !usernameSearch.isBlank()) {
            String q = usernameSearch.toLowerCase();
            stream = stream.filter(p -> p.getUsername() != null && p.getUsername().toLowerCase().contains(q));
        }
        List<PlayerResponse> allPlayers = stream.toList();
        int totalElements = allPlayers.size();
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 1;
        int from = page * size;
        int to = Math.min(from + size, totalElements);
        List<PlayerResponse> content = (from >= totalElements) ? List.of() : allPlayers.subList(from, to);
        return new PagedResponse<>(content, page, size, totalElements, totalPages, page >= totalPages - 1);
    }

    public PlayerResponse findById(Long id) {
        return Optional.ofNullable(storage.players.get(id))
                .orElseThrow(() -> new ResourceNotFoundException("Player", id));
    }

    public PlayerResponse create(CreatePlayerRequest request) {
        long id = storage.playerSequence.incrementAndGet();

        PlayerResponse player = PlayerResponse.builder()
                .id(id)
                .username(request.username())
                .region(request.region())
                .rating(1000)
                .status(PlayerStatus.ONLINE)
                .matchesPlayed(0)
                .wins(0)
                .winRate(0.0)
                .build();

        storage.players.put(id, player);
        return player;
    }

    public PlayerResponse update(Long id, UpdatePlayerRequest request) {
        PlayerResponse existing = findById(id);

        PlayerResponse updated = PlayerResponse.builder()
                .id(id)
                .username(request.username())
                .region(request.region())
                .rating(existing.getRating())
                .status(existing.getStatus())
                .matchesPlayed(existing.getMatchesPlayed())
                .wins(existing.getWins())
                .winRate(existing.getWinRate())
                .build();

        storage.players.put(id, updated);
        return updated;
    }

    public PlayerResponse patchPlayer(Long id, PatchPlayerRequest request) {
        PlayerResponse existing = findById(id);

        if (request.isReady() != null && existing.getStatus() == PlayerStatus.IN_MATCH) {
            throw new InvalidRoomStateException(
                    "set ready flag",
                    existing.getStatus().name(),
                    "WAITING or READY"
            );
        }
        String newUsername = request.username() != null ? request.username() : existing.getUsername();
        String newRegion = request.region() != null ? request.region() : existing.getRegion();

        PlayerResponse updated = PlayerResponse.builder()
                .id(id)
                .username(newUsername)
                .region(newRegion)
                .rating(existing.getRating())
                .status(existing.getStatus())
                .matchesPlayed(existing.getMatchesPlayed())
                .wins(existing.getWins())
                .winRate(existing.getWinRate())
                .build();

        storage.players.put(id, updated);
        if (request.isReady() != null) {
            Long roomId = findRoomIdByPlayerId(id);
            if (roomId != null) {
                storage.readyFlags.put(id, request.isReady());
                roomService.recalculateRoomMetrics(roomId);
            }
        }
        return updated;
    }

    public void delete(Long id) {
        PlayerResponse player = findById(id);
        Long roomId = findRoomIdByPlayerId(id);
        if (roomId != null) {
            roomService.leaveRoom(roomId, new LeaveRoomRequest(id));
        } else {
            storage.readyFlags.remove(id);
        }
        storage.players.remove(id);
    }

    public Long findRoomIdByPlayerId(Long playerId) {
        return storage.playerToRoom.get(playerId);
    }

    public void updateStatus(Long playerId, PlayerStatus newStatus) {
        PlayerResponse existing = storage.players.get(playerId);
        if (existing == null) {
            return;
        }
        PlayerResponse updated = PlayerResponse.builder()
                .id(existing.getId())
                .username(existing.getUsername())
                .region(existing.getRegion())
                .rating(existing.getRating())
                .status(newStatus)
                .matchesPlayed(existing.getMatchesPlayed())
                .wins(existing.getWins())
                .winRate(existing.getWinRate())
                .build();

        storage.players.put(playerId, updated);
    }

    public void updateMmr(Long playerId, int mmrChange) {
        PlayerResponse existing = storage.players.get(playerId);
        if (existing == null) return;

        int newMmr = Math.max(0, existing.getRating() + mmrChange);
        int newMatchesPlayed = existing.getMatchesPlayed() + 1;
        int newWins = existing.getWins() + (mmrChange > 0 ? 1 : 0);
        double newWinRate = newMatchesPlayed > 0
                ? (newWins * 100.0) / newMatchesPlayed
                : 0.0;

        PlayerResponse updated = PlayerResponse.builder()
                .id(existing.getId())
                .username(existing.getUsername())
                .region(existing.getRegion())
                .rating(newMmr)
                .status(existing.getStatus())
                .matchesPlayed(newMatchesPlayed)
                .wins(newWins)
                .winRate(newWinRate)
                .build();

        storage.players.put(playerId, updated);
    }

    public void updateStatusBatch(Collection<Long> playerIds, PlayerStatus newStatus) {
        playerIds.forEach(id -> updateStatus(id, newStatus));
    }

    public PlayerSummaryResponse toSummary(PlayerResponse player) {
        return PlayerSummaryResponse.builder()
                .id(player.getId())
                .username(player.getUsername())
                .rating(player.getRating())
                .status(player.getStatus())
                .winRate(player.getWinRate())
                .build();
    }
}
