package edu.rutmiit.demo.demorest.controllers;

import edu.rutmiit.demo.matchmakingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.room.*;
import edu.rutmiit.demo.matchmakingapicontract.endpoints.RoomApi;
import edu.rutmiit.demo.matchmakingapicontract.enums.RoomStatus;
import edu.rutmiit.demo.matchmakingapicontract.exception.ResourceNotFoundException;
import edu.rutmiit.demo.demorest.assemblers.RoomModelAssembler;
import edu.rutmiit.demo.demorest.assemblers.RoomSummaryAssembler;
import edu.rutmiit.demo.demorest.service.RoomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RoomController implements RoomApi {

    private final RoomService roomService;
    private final RoomModelAssembler roomModelAssembler;
    private final RoomSummaryAssembler roomSummaryAssembler;
    private final PagedResourcesAssembler<RoomSummaryResponse> pagedSummariesAssembler;

    public RoomController(RoomService roomService,
                          RoomModelAssembler roomModelAssembler,
                          RoomSummaryAssembler roomSummaryAssembler,
                          PagedResourcesAssembler<RoomSummaryResponse> pagedSummariesAssembler) {
        this.roomService = roomService;
        this.roomModelAssembler = roomModelAssembler;
        this.roomSummaryAssembler = roomSummaryAssembler;
        this.pagedSummariesAssembler = pagedSummariesAssembler;
    }

    @Override
    public PagedModel<EntityModel<RoomSummaryResponse>> getAllRooms(String region, RoomStatus status, int page, int size) {
        PagedResponse<RoomSummaryResponse> paged = roomService.findAll(region, status, page, size);

        Page<RoomSummaryResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedSummariesAssembler.toModel(springPage, roomSummaryAssembler);
    }

    @Override
    public EntityModel<RoomResponse> getRoomById(Long id) {
        return roomModelAssembler.toModel(roomService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<RoomResponse>> createRoom(CreateRoomRequest request) {
        RoomResponse created = roomService.createRoom(request);
        EntityModel<RoomResponse> model = roomModelAssembler.toModel(created);

        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<RoomResponse> updateRoom(Long id, UpdateRoomRequest request) {
        return roomModelAssembler.toModel(roomService.updateRoom(id, request));
    }
    @Override
    public EntityModel<RoomResponse> patchRoom(Long id, PatchRoomRequest request) {
        return roomModelAssembler.toModel(roomService.patchRoom(id, request));
    }
    @Override
    public void deleteRoom(Long id) {
        roomService.deleteRoom(id);
    }
    @Override
    public EntityModel<RoomResponse> joinRoom(Long id, JoinRoomRequest request) {
        RoomResponse room = roomService.joinRoom(id, request);
        return roomModelAssembler.toModel(room);
    }
    @Override
    public ResponseEntity<EntityModel<RoomResponse>> leaveRoom(Long id, LeaveRoomRequest request) {
        roomService.leaveRoom(id, request);
        try {
            RoomResponse room = roomService.findById(id);
            EntityModel<RoomResponse> model = roomModelAssembler.toModel(room);
            return ResponseEntity.ok(model);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.noContent().build();
        }
    }
    @Override
    public EntityModel<RoomResponse> startMatch(Long id, StartMatchRequest request) {
        RoomResponse room = roomService.startMatch(id, request);
        return roomModelAssembler.toModel(room);
    }
    @Override
    public EntityModel<RoomResponse> finishMatch(Long id, FinishMatchRequest request) {
        RoomResponse room = roomService.finishMatch(id, request);
        return roomModelAssembler.toModel(room);
    }
}