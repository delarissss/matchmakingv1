package edu.rutmiit.demo.demorest.assemblers;

import edu.rutmiit.demo.matchmakingapicontract.dto.room.RoomSummaryResponse;
import edu.rutmiit.demo.demorest.controllers.RoomController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class RoomSummaryAssembler
        implements RepresentationModelAssembler<RoomSummaryResponse, EntityModel<RoomSummaryResponse>> {

    @Override
    public EntityModel<RoomSummaryResponse> toModel(RoomSummaryResponse summary) {
        return EntityModel.of(summary,
                // self: GET /api/rooms/{id}
                linkTo(methodOn(RoomController.class)
                        .getRoomById(summary.getId())).withSelfRel(),

                // collection: GET /api/rooms?page=0&size=20
                linkTo(methodOn(RoomController.class)
                        .getAllRooms(null, null,0, 20)).withRel("collection")
        );
    }
}