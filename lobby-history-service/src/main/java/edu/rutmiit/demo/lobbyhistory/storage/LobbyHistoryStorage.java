package edu.rutmiit.demo.lobbyhistory.storage;

import edu.rutmiit.demo.lobbyhistory.model.LobbyRecord;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class LobbyHistoryStorage {

    private final ConcurrentLinkedDeque<LobbyRecord> entries = new ConcurrentLinkedDeque<>();
    private final AtomicLong sequence = new AtomicLong(0);
    private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();
    public boolean isDuplicate(String eventId) {
        return !processedEventIds.add(eventId);
    }

    public LobbyRecord save(LobbyRecord entry) {
        LobbyRecord numbered = new LobbyRecord(
                sequence.incrementAndGet(),
                entry.eventId(),
                entry.eventType(),
                entry.source(),
                entry.eventTimestamp(),
                entry.receivedAt(),
                entry.description()
        );
        entries.addFirst(numbered);
        return numbered;
    }

    public List<LobbyRecord> findLatest(int limit) {
        return entries.stream()
                .limit(limit)
                .toList();
    }

    public List<LobbyRecord> findAll() {
        return List.copyOf(entries);
    }

    public int count() {
        return entries.size();
    }
}
