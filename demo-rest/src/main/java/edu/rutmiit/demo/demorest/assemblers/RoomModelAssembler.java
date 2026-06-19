package edu.rutmiit.demo.demorest.assemblers;

import edu.rutmiit.demo.matchmakingapicontract.dto.room.RoomResponse;
import edu.rutmiit.demo.matchmakingapicontract.enums.RoomStatus;
import edu.rutmiit.demo.demorest.controllers.PlayerController;
import edu.rutmiit.demo.demorest.controllers.RoomController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RoomModelAssembler
        implements RepresentationModelAssembler<RoomResponse, EntityModel<RoomResponse>> {

    @Override
    public EntityModel<RoomResponse> toModel(RoomResponse room) {
        EntityModel<RoomResponse> model = EntityModel.of(room,
                // self: GET /api/rooms/{id}
                linkTo(methodOn(RoomController.class)
                        .getRoomById(room.getId())).withSelfRel(),

                // collection: GET /api/rooms?page=0&size=20
                linkTo(methodOn(RoomController.class)
                        .getAllRooms(null, null,0, 20)).withRel("collection"),

                // creator: GET /api/players/{creatorId}
                linkTo(methodOn(PlayerController.class)
                        .getPlayerById(room.getCreatorId())).withRel("creator")
        );

        if (room.getStatus() == RoomStatus.WAITING) {
            model.add(linkTo(methodOn(RoomController.class)
                    .joinRoom(room.getId(), null)).withRel("join"));
        }

        if (room.getStatus() == RoomStatus.WAITING
                || room.getStatus() == RoomStatus.READY) {
            model.add(linkTo(methodOn(RoomController.class)
                    .leaveRoom(room.getId(), null)).withRel("leave"));
        }

        if (room.getStatus() == RoomStatus.READY) {
            model.add(linkTo(methodOn(RoomController.class)
                    .startMatch(room.getId(), null)).withRel("start"));
        }
        if (room.getStatus() == RoomStatus.IN_MATCH) {
            model.add(linkTo(methodOn(RoomController.class)
                    .finishMatch(room.getId(), null)).withRel("finish"));
        }

        return model;
    }
}