package edu.rutmiit.demo.lobbyhistory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа lobby-history-service (порт 8081).
 * Принимает доменные события из RabbitMQ и ведёт журнал истории лобби.
 */
@SpringBootApplication
public class LobbyHistoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LobbyHistoryServiceApplication.class, args);
    }
}