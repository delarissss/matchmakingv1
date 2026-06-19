package edu.rutmiit.demo.demorest.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import edu.rutmiit.demo.demorest.graphql.types.*;
import edu.rutmiit.demo.demorest.service.RoomService;
import edu.rutmiit.demo.matchmakingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.room.*;
import edu.rutmiit.demo.matchmakingapicontract.enums.RoomStatus;

@DgsComponent
public class RoomDataFetcher {

    private final RoomService roomService;

    public RoomDataFetcher(RoomService roomService) {
        this.roomService = roomService;
    }
    @DgsQuery
    public RoomResponse room(@InputArgument String id) {
        return roomService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public RoomSummaryConnectionGql rooms(
            @InputArgument RoomFilterGql filter,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        String region = null;
        RoomStatus status = null;

        if (filter != null) {
            region = filter.region();
            status = filter.status();
        }

        PagedResponse<RoomSummaryResponse> paged = roomService.findAll(
                region, status, pageNum, pageSize);

        return new RoomSummaryConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(),
                        paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }

    @DgsMutation
    public RoomResponse createRoom(@InputArgument CreateRoomInputGql input) {
        CreateRoomRequest request = new CreateRoomRequest(
                Long.parseLong(input.creatorId()),
                input.name()
        );
        return roomService.createRoom(request);
    }


    @DgsMutation
    public RoomResponse updateRoom(@InputArgument String id,
                                   @InputArgument UpdateRoomInputGql input) {
        UpdateRoomRequest request = new UpdateRoomRequest(Long.parseLong(id), input.name());
        return roomService.updateRoom(Long.parseLong(id), request);
    }

    @DgsMutation
    public RoomResponse patchRoom(@InputArgument String id,
                                  @InputArgument PatchRoomInputGql input) {
        PatchRoomRequest request = new PatchRoomRequest(Long.parseLong(id), input.name());
        return roomService.patchRoom(Long.parseLong(id), request);
    }

    @DgsMutation
    public boolean deleteRoom(@InputArgument String id) {
        roomService.deleteRoom(Long.parseLong(id));
        return true;
    }

    @DgsMutation
    public RoomResponse joinRoom(@InputArgument String roomId,
                                 @InputArgument JoinRoomInputGql input) {
        JoinRoomRequest request = new JoinRoomRequest(
                Long.parseLong(input.playerId()),
                input.team()
        );
        return roomService.joinRoom(Long.parseLong(roomId), request);
    }

    @DgsMutation
    public RoomResponse leaveRoom(@InputArgument String roomId,
                                  @InputArgument LeaveRoomInputGql input) {
        Long id = Long.parseLong(roomId);
        LeaveRoomRequest request = new LeaveRoomRequest(
                Long.parseLong(input.playerId())
        );
        roomService.leaveRoom(id, request);
        try {
            return roomService.findById(id);
        } catch (Exception e) {
            return null;
        }
    }

    @DgsMutation
    public RoomResponse startMatch(@InputArgument String roomId,
                                   @InputArgument StartMatchInputGql input) {
        StartMatchRequest request = new StartMatchRequest(
                Long.parseLong(input.playerId())
        );
        return roomService.startMatch(Long.parseLong(roomId), request);
    }

    @DgsMutation
    public RoomResponse finishMatch(@InputArgument String roomId,
                                    @InputArgument FinishMatchInputGql input) {
        FinishMatchRequest request =
                new FinishMatchRequest(
                        Long.parseLong(input.playerId()),
                        input.winningTeam()
                );
        return roomService.finishMatch(Long.parseLong(roomId), request);
    }

    @DgsQuery
    public RoomSummaryConnectionGql roomsByStatus(
            @InputArgument RoomStatus status,
            @InputArgument Integer page,
            @InputArgument Integer size) {

        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 20;

        PagedResponse<RoomSummaryResponse> paged = roomService.findAll(
                null,
                status,
                pageNum,
                pageSize);

        return new RoomSummaryConnectionGql(
                paged.content(),
                new PageInfoGql(paged.pageNumber(), paged.pageSize(),
                        paged.totalPages(), paged.last()),
                (int) paged.totalElements());
    }
}