package edu.rutmiit.demo.demorest.assemblers;

import edu.rutmiit.demo.matchmakingapicontract.dto.player.PlayerResponse;
import edu.rutmiit.demo.demorest.controllers.PlayerController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class PlayerModelAssembler implements RepresentationModelAssembler<PlayerResponse, EntityModel<PlayerResponse>> {
    @Override
    public EntityModel<PlayerResponse> toModel(PlayerResponse player) {
        EntityModel<PlayerResponse> model = EntityModel.of(player,
                // self: GET /api/players/{id}
                linkTo(methodOn(PlayerController.class)
                        .getPlayerById(player.getId())).withSelfRel(),

                // collection: GET /api/players?page=0&size=20
                linkTo(methodOn(PlayerController.class)
                        .getAllPlayers(null, null, null, 0, 20)).withRel("collection"),

                // update: PUT /api/players/{id}
                linkTo(methodOn(PlayerController.class)
                        .updatePlayer(player.getId(), null)).withRel("update"),

                // patch: PATCH /api/players/{id} — ключевая ссылка для isReady
                linkTo(methodOn(PlayerController.class)
                        .patchPlayer(player.getId(), null)).withRel("patch"),

                // delete: DELETE /api/players/{id}
                linkTo(methodOn(PlayerController.class)
                        .deletePlayer(player.getId())).withRel("delete"));
        return model;
    }
}
