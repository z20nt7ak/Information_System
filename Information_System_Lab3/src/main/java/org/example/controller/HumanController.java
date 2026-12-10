package org.example.controller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.dto.CoordinatesDto;
import org.example.dto.HumanDto;
import org.example.service.HumanService;
import org.example.utility.WebSocket;

import java.util.List;
import java.util.Map;

@Path("humans")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class HumanController {

    @Inject
    HumanService humanService;

    @POST
    public HumanDto createHuman(HumanDto humanDto) {
        HumanDto result = humanService.addHuman(humanDto);
        WebSocket.broadcast("humans_created");
        return result;
    }

    @GET
    public List<HumanDto> getAllHumans() {
        return humanService.loadAllHumans();
    }


    @PUT
    @Path("/{id}")
    public Response updateHuman(@PathParam("id") Integer id, HumanDto humanDto) {
        try {
            humanDto.setId(id);
            humanService.updateHuman(humanDto);
            WebSocket.broadcast("humans_updated");
            return Response.ok().build();
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException(
                    Response.status(Response.Status.BAD_REQUEST)
                            .entity(e.getMessage())
                            .type(MediaType.TEXT_PLAIN)
                            .build()
            );
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteHuman(@PathParam("id") Integer id) {
        try {
            humanService.deleteHuman(id);
            WebSocket.broadcast("humans_deleted");
            return Response.ok().build();
        } catch (IllegalArgumentException e) {
            throw new WebApplicationException(
                    Response.status(Response.Status.CONFLICT)
                            .entity(e.getMessage())
                            .type(MediaType.TEXT_PLAIN)
                            .build()
            );
        }
    }

    @GET
    @Path("/pagination")
    public Response getAllHumans(@QueryParam("page") int page, @QueryParam("size") int size) {
        List<HumanDto> content = humanService.getHumansPage(page, size);
        long humans = humanService.countHumans();
        return Response.ok().entity(Map.of("content", content, "page", page, "size", size, "total", humans)).build();
    }
}
