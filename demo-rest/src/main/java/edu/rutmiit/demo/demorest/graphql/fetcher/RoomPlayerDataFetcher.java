package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsData;
import com.netflix.graphql.dgs.DgsDataFetchingEnvironment;
import edu.rutmiit.demo.demorest.service.PlayerService;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.room.RoomResponse;

@DgsComponent
public class RoomPlayerDataFetcher {

    private final PlayerService playerService;

    public RoomPlayerDataFetcher(PlayerService playerService) {
        this.playerService = playerService;
    }

    @DgsData(parentType = "Room", field = "creator")
    public PlayerResponse creator(DgsDataFetchingEnvironment dfe) {
        RoomResponse room = dfe.getSource();
        if (room.getCreatorId() == null) {
            return null;
        }
        return playerService.findById(room.getCreatorId());
    }
}