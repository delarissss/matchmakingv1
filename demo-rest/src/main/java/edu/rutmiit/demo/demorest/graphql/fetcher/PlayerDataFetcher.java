package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.demorest.graphql.types.CreatePlayerInputGql;
import edu.rutmiit.demo.demorest.graphql.types.PatchPlayerInputGql;
import edu.rutmiit.demo.demorest.graphql.types.PlayerConnectionGql;
import edu.rutmiit.demo.demorest.graphql.types.PlayerFilterGql;
import edu.rutmiit.demo.demorest.graphql.types.PageInfoGql;
import edu.rutmiit.demo.demorest.graphql.types.UpdatePlayerInputGql;
import edu.rutmiit.demo.demorest.service.PlayerService;
import edu.rutmiit.demo.matchmakingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.CreatePlayerRequest;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.PatchPlayerRequest;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.UpdatePlayerRequest;

@DgsComponent
public class PlayerDataFetcher {

    private final PlayerService playerService;

    public PlayerDataFetcher(PlayerService playerService) {
        this.playerService = playerService;
    }

    @DgsQuery
    public PlayerResponse player(@InputArgument String id) {
        return playerService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public PlayerConnectionGql players(
            @InputArgument PlayerFilterGql filter,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        String region = null;
        var status = (edu.rutmiit.demo.matchmakingapicontract.enums.PlayerStatus) null;
        String usernameSearch = null;

        if (filter != null) {
            region = filter.region();
            status = filter.status();
            usernameSearch = filter.usernameSearch();
        }

        PagedResponse<PlayerResponse> paged = playerService.findAll(
                region, status, usernameSearch, pageNum, pageSize);

        return new PlayerConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(),
                        paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }

    @DgsMutation
    public PlayerResponse createPlayer(@InputArgument CreatePlayerInputGql input) {
        CreatePlayerRequest request = new CreatePlayerRequest(
                input.username(),
                input.region()
        );
        return playerService.create(request);
    }

    @DgsMutation
    public PlayerResponse updatePlayer(@InputArgument String id,
                                       @InputArgument UpdatePlayerInputGql input) {
        UpdatePlayerRequest request = new UpdatePlayerRequest(
                input.username(),
                input.region()
        );
        return playerService.update(Long.parseLong(id), request);
    }

    @DgsMutation
    public PlayerResponse patchPlayer(@InputArgument String id,
                                      @InputArgument PatchPlayerInputGql input) {
        PatchPlayerRequest request = new PatchPlayerRequest(
                input.username(),
                input.region(),
                input.isReady()
        );
        return playerService.patchPlayer(Long.parseLong(id), request);
    }

    @DgsMutation
    public boolean deletePlayer(@InputArgument String id) {
        playerService.delete(Long.parseLong(id));
        return true;
    }
}
