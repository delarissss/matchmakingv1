package edu.rutmiit.demo.lobbyhistory.controller;

import edu.rutmiit.demo.lobbyhistory.model.LobbyRecord;
import edu.rutmiit.demo.lobbyhistory.storage.LobbyHistoryStorage;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/history")
public class LobbyHistoryController {

    private final LobbyHistoryStorage storage;

    public LobbyHistoryController(LobbyHistoryStorage storage) {
        this.storage = storage;
    }

    @GetMapping
    public Map<String, Object> getHistory(
            @RequestParam(defaultValue = "100") int limit) {

        List<LobbyRecord> entries = storage.findLatest(limit);

        return Map.of(
                "totalEntries", storage.count(),
                "showing", entries.size(),
                "entries", entries
        );
    }

    @GetMapping("/room/{roomId}")
    public Map<String, Object> getHistoryByRoom(@PathVariable Long roomId) {
        String searchToken = String.valueOf(roomId);

        List<LobbyRecord> entries = storage.findAll().stream()
                .filter(r -> r.description().contains(searchToken))
                .toList();

        return Map.of(
                "roomId", roomId,
                "count", entries.size(),
                "entries", entries
        );
    }

    @GetMapping("/player/{playerIdentifier}")
    public Map<String, Object> getHistoryByPlayer(@PathVariable String playerIdentifier) {
        List<LobbyRecord> entries = storage.findAll().stream()
                .filter(r -> r.description().contains(playerIdentifier))
                .toList();

        return Map.of(
                "player", playerIdentifier,
                "count", entries.size(),
                "entries", entries
        );
    }
}