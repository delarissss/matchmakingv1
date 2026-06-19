package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerSummaryResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.room.RoomResponse;
import graphql.execution.instrumentation.Instrumentation;
import graphql.execution.instrumentation.tracing.TracingInstrumentation;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.stream.Stream;

@DgsComponent
public class RoomRatingDataFetcher {
    @DgsData(parentType = "Room", field = "averageRating")
    public Double averageRating(DgsDataFetchingEnvironment dfe) {
        RoomResponse room = dfe.getSource();
        List<PlayerSummaryResponse> teamA = room.getPlayersTeamA();
        List<PlayerSummaryResponse> teamB = room.getPlayersTeamB();
        double average = Stream.concat(
                        safeStream(teamA),
                        safeStream(teamB))
                .mapToInt(PlayerSummaryResponse::getRating)
                .average()
                .orElse(Double.NaN);

        return Double.isNaN(average) ? null : average;
    }
    private Stream<PlayerSummaryResponse> safeStream(List<PlayerSummaryResponse> list) {
        return list != null ? list.stream() : Stream.empty();
    }
    @Bean
    public Instrumentation tracingInstrumentation() {
        return new TracingInstrumentation();
    }
}