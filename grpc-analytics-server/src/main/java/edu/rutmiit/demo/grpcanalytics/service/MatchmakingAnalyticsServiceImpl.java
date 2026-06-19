package edu.rutmiit.demo.grpcanalytics.service;

import edu.rutmiit.demo.grpc.MatchmakingAnalyticsServiceGrpc;
import edu.rutmiit.demo.grpc.PlayerMetricsRequest;
import edu.rutmiit.demo.grpc.PlayerMetricsResponse;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MatchmakingAnalyticsServiceImpl
        extends MatchmakingAnalyticsServiceGrpc.MatchmakingAnalyticsServiceImplBase{

    private static final Logger log = LoggerFactory.getLogger(MatchmakingAnalyticsServiceImpl.class);
    @Override
    public void analyzePlayerProfile(PlayerMetricsRequest request,
                                     StreamObserver<PlayerMetricsResponse> responseObserver) {

        log.info("gRPC запрос: анализ игрока id={}, mmr={}, team={}, roomId={}",
                request.getPlayerId(), request.getMmr(),
                request.getTeam(), request.getRoomId());

        String rankedTier = calculateRankedTier(request.getMmr());

        PlayerMetricsResponse response = PlayerMetricsResponse.newBuilder()
                .setPlayerId(request.getPlayerId())
                .setRankedTier(rankedTier)
                .build();

        log.info("gRPC ответ: игрок id={}, mmr={} → {}",
                response.getPlayerId(), request.getMmr(), response.getRankedTier());
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
    private String calculateRankedTier(int mmr) {
        if (mmr < 100) return "Без ранга";
        if (mmr < 500) return "Уровень 1";
        if (mmr < 750) return "Уровень 2";
        if (mmr < 900) return "Уровень 3";
        if (mmr < 1050) return "Уровень 4";
        if (mmr < 1200) return "Уровень 5";
        if (mmr < 1350) return "Уровень 6";
        if (mmr < 1500) return "Уровень 7";
        if (mmr < 1750) return "Уровень 8";
        if (mmr < 2000) return "Уровень 9";
        return "Уровень 10";
    }
}