package edu.rutmiit.demo.demorest.controllers;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api")
public class RootController {

    @GetMapping
    public RepresentationModel<?> getRoot() {
        RepresentationModel<?> rootModel = new RepresentationModel<>();
        rootModel.add(
                linkTo(methodOn(PlayerController.class)
                        .getAllPlayers(null, null, null, 0, 20)).withRel("players"),
                linkTo(methodOn(RoomController.class)
                        .getAllRooms(null, null, 0, 20)).withRel("rooms")
        );
        rootModel.add(
                Link.of("http://localhost:8081/api/history").withRel("history"),
                linkTo(methodOn(PlayerController.class).getAllPlayers(null, null, null, 0, 20)).withRel("players"),
                linkTo(methodOn(RoomController.class).getAllRooms(null, null, 0, 20)).withRel("rooms")
        );

        return rootModel;
    }
}

