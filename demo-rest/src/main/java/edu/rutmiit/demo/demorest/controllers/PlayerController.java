package edu.rutmiit.demo.demorest.controllers;

import edu.rutmiit.demo.matchmakingapicontract.dto.PagedResponse;
import edu.rutmiit.demo.matchmakingapicontract.dto.player.*;
import edu.rutmiit.demo.matchmakingapicontract.endpoints.PlayerApi;
import edu.rutmiit.demo.demorest.assemblers.PlayerModelAssembler;
import edu.rutmiit.demo.demorest.service.PlayerService;
import edu.rutmiit.demo.matchmakingapicontract.enums.PlayerStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PlayerController implements PlayerApi {

    private final PlayerService playerService;
    private final PlayerModelAssembler playerModelAssembler;
    private final PagedResourcesAssembler<PlayerResponse> pagedPlayersAssembler;

    public PlayerController(PlayerService playerService,
                            PlayerModelAssembler playerModelAssembler,
                            PagedResourcesAssembler<PlayerResponse> pagedPlayersAssembler) {
        this.playerService = playerService;
        this.playerModelAssembler = playerModelAssembler;
        this.pagedPlayersAssembler = pagedPlayersAssembler;
    }

    @Override
    public PagedModel<EntityModel<PlayerResponse>> getAllPlayers(String region, PlayerStatus status, String usernameSearch, int page, int size) {
        PagedResponse<PlayerResponse> paged = playerService.findAll(region, status, usernameSearch, page, size);
        Page<PlayerResponse> springPage = new PageImpl<>(
                paged.content(),
                PageRequest.of(paged.pageNumber(), paged.pageSize()),
                paged.totalElements()
        );
        return pagedPlayersAssembler.toModel(springPage, playerModelAssembler);
    }

    @Override
    public EntityModel<PlayerResponse> getPlayerById(Long id) {
        return playerModelAssembler.toModel(playerService.findById(id));
    }

    @Override
    public ResponseEntity<EntityModel<PlayerResponse>> createPlayer(CreatePlayerRequest request) {
        PlayerResponse created = playerService.create(request);
        EntityModel<PlayerResponse> model = playerModelAssembler.toModel(created);
        return ResponseEntity
                .created(model.getRequiredLink("self").toUri())
                .body(model);
    }

    @Override
    public EntityModel<PlayerResponse> updatePlayer(Long id, UpdatePlayerRequest request) {
        return playerModelAssembler.toModel(playerService.update(id, request));
    }

    @Override
    public EntityModel<PlayerResponse> patchPlayer(Long id, PatchPlayerRequest request) {
        return playerModelAssembler.toModel(playerService.patchPlayer(id, request));
    }

    @Override
    public ResponseEntity<Void> deletePlayer(Long id) {
        playerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}