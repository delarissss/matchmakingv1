package edu.rutmiit.demo.demorest.storage;

import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerSummaryResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.room.RoomResponse;
import edu.rutmiit.demo.matchmakingapicontract.enums.*;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryStorage {
    public final Map<Long, PlayerResponse> players = new ConcurrentHashMap<>();
    public final Map<Long, RoomResponse> rooms = new ConcurrentHashMap<>();
    public final Map<Long, Boolean> readyFlags = new ConcurrentHashMap<>();
    public final Map<Long, Long> playerToRoom = new ConcurrentHashMap<>();
    public final AtomicLong playerSequence = new AtomicLong(0);
    public final AtomicLong roomSequence = new AtomicLong(0);
    @PostConstruct
    public void init() {
        // Игрок 1: Создатель тестовой комнаты
        long player1Id = playerSequence.incrementAndGet();
        PlayerResponse player1 = PlayerResponse.builder()
                .id(player1Id)
                .username("ProGamer#1234")
                .region("Moscow")
                .rating(1500)
                .status(PlayerStatus.ONLINE)
                .matchesPlayed(42)
                .wins(28)
                .winRate(66.7)
                .build();
        players.put(player1Id, player1);
        readyFlags.put(player1Id, false);

        // Игрок 2
        long player2Id = playerSequence.incrementAndGet();
        PlayerResponse player2 = PlayerResponse.builder()
                .id(player2Id)
                .username("CasualPlayer#5678")
                .region("Moscow")
                .rating(1200)
                .status(PlayerStatus.ONLINE)
                .matchesPlayed(15)
                .wins(7)
                .winRate(46.7)
                .build();
        players.put(player2Id, player2);
        readyFlags.put(player2Id, false);

        // Игрок 3
        long player3Id = playerSequence.incrementAndGet();
        PlayerResponse player3 = PlayerResponse.builder()
                .id(player3Id)
                .username("NoobMaster#9999")
                .region("SaintPetersburg")
                .rating(800)
                .status(PlayerStatus.ONLINE)
                .matchesPlayed(3)
                .wins(1)
                .winRate(33.3)
                .build();
        players.put(player3Id, player3);
        readyFlags.put(player3Id, false);

        // Создаём тестовую комнату полностью согласованно
        long room1Id = roomSequence.incrementAndGet();

        PlayerSummaryResponse creatorSummary = PlayerSummaryResponse.builder()
                .id(player1Id)
                .username(player1.getUsername())
                .rating(player1.getRating())
                .status(PlayerStatus.IN_ROOM)
                .winRate(player1.getWinRate())
                .build();

        RoomResponse room1 = RoomResponse.builder()
                .id(room1Id)
                .name("Ranked Lobby #1")
                .creatorId(player1Id)
                .region("Moscow")
                .status(RoomStatus.WAITING)
                .currentPlayersCountTeamA(1)
                .currentPlayersCountTeamB(0)
                .readyPlayersCount(0)
                .playersTeamA(List.of(creatorSummary))
                .playersTeamB(List.of())
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .build();
        rooms.put(room1Id, room1);

        // Синхронизируем связи
        playerToRoom.put(player1Id, room1Id);
        readyFlags.put(player1Id, false);

        // Обновляем статус создателя — он теперь IN_ROOM
        players.put(player1Id, PlayerResponse.builder()
                .id(player1Id)
                .username(player1.getUsername())
                .region(player1.getRegion())
                .rating(player1.getRating())
                .status(PlayerStatus.IN_ROOM)
                .matchesPlayed(player1.getMatchesPlayed())
                .wins(player1.getWins())
                .winRate(player1.getWinRate())
                .build());
    }
}
