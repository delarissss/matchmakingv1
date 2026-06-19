package edu.rutmiit.demo.lobbyhistory.model;

import java.time.Instant;

public record LobbyRecord(

        // Порядковый номер записи в журнале (для сортировки и пагинации)
        long sequenceNumber,

        // Идентификатор события из EventMetadata — связь с исходным сообщением
        String eventId,

        // Тип события
        String eventType,

        // Сервис-источник события
        String source,

        // Момент создания события (на стороне publisher)
        Instant eventTimestamp,

        // Момент получения события
        Instant receivedAt,

        // Человекочитаемое описание
        String description
) {}
