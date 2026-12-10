package org.example.controller;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.dto.CityDto;
import org.example.dto.CoordinatesDto;
import org.example.service.CoordinatesService;
import org.example.utility.WebSocket;

import java.util.List;
import java.util.Map;

@Path("coordinates")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class CoordinatesController {

    @Inject
    private CoordinatesService coordinatesService;

    @POST
    public CoordinatesDto createCoordinates(CoordinatesDto coordinatesDto) {
        CoordinatesDto result = coordinatesService.addCoordinates(coordinatesDto);
        WebSocket.broadcast("coordinates_created");
        return result;
    }

    @GET
    public List<CoordinatesDto> getAllCoordinates() {
        return coordinatesService.loadAllCoordinates();
    }

    @PUT
    @Path("/{id}")
    public Response updateCoordinates(@PathParam("id") Integer id, CoordinatesDto coordinatesDto) {
        try {
             coordinatesDto.setId(id);
             coordinatesService.modifyCoordinates(coordinatesDto);
            WebSocket.broadcast("coordinates_updated");
            return Response.ok().build();
        } catch (RuntimeException e) {
            throw new WebApplicationException(
                    Response.status(jakarta.ws.rs.core.Response.Status.BAD_REQUEST)
                            .entity(e.getMessage())
                            .type(MediaType.TEXT_PLAIN)
                            .build()
            );
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteCoordinates(@PathParam("id") Integer id) {
        try {
            coordinatesService.deleteCoordinates(id);
            WebSocket.broadcast("coordinates_deleted");
            return Response.ok().build();
        } catch (RuntimeException e) {
            throw new WebApplicationException(
                    Response.status(jakarta.ws.rs.core.Response.Status.CONFLICT)
                            .entity(e.getMessage())
                            .type(MediaType.TEXT_PLAIN)
                            .build()
            );
        }
    }

    @GET
    @Path("/pagination")
    public Response getAllCoordinates(@QueryParam("page") int page, @QueryParam("size") int size) {
        List<CoordinatesDto> content = coordinatesService.getCoordinatesPage(page, size);
        long coordinates = coordinatesService.countCoordinates();
        return Response.ok().entity(Map.of("content", content, "page", page, "size", size, "total", coordinates)).build();
    }
}
