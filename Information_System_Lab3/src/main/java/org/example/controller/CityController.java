package org.example.controller;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.dto.CityDto;
import org.example.service.CityService;
import org.example.utility.WebSocket;

import java.util.List;
import java.util.Map;

@Path("cities")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class CityController {

    @Inject
    private CityService cityService;

    @POST
    public Response createCity(@Valid CityDto cityDto) {
        try {
            cityService.addCity(cityDto);
            WebSocket.broadcast("city_created");
            return Response.ok().build();
        } catch (RuntimeException e) {
            throw new WebApplicationException(
                    Response.status(Response.Status.CONFLICT)
                            .entity(e.getMessage())
                            .type(MediaType.TEXT_PLAIN)
                            .build()
            );
        }
    }

    @GET
    public Response getAllCities(@QueryParam("page") int page, @QueryParam("size") int size) {
        List<CityDto> content = cityService.getCitiesPage(page, size);
        long cities = cityService.countCities();
        return Response.ok().entity(Map.of("content", content, "page", page, "size", size, "total", cities)).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateCity(@PathParam("id") Integer id, @Valid CityDto cityDto) {
        try {
            cityDto.setId(id);
            cityService.modifyCity(cityDto);
            WebSocket.broadcast("city_updated");
            return Response.ok().build();
        }catch (RuntimeException e) {
            throw new WebApplicationException(
                    Response.status(Response.Status.CONFLICT)
                            .entity(e.getMessage())
                            .type(MediaType.TEXT_PLAIN)
                            .build()
            );
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteCity(@PathParam("id") Integer id) {
        try {
            cityService.removeCity(id);
            WebSocket.broadcast("city_deleted");
            return Response.ok().build();
        } catch (RuntimeException e) {
            throw new WebApplicationException(
                    Response.status(Response.Status.CONFLICT)
                            .entity(e.getMessage())
                            .type(MediaType.TEXT_PLAIN)
                            .build()
            );
        }
    }

    @GET
    @Path("/{id}")
    public Response getCityById(@PathParam("id") Integer id) {
        try {
            CityDto city = cityService.getCityById(id);
            return Response.ok(city).build();
        } catch (RuntimeException e) {
            throw new WebApplicationException(
                    Response.status(Response.Status.NOT_FOUND)
                            .entity(e.getMessage())
                            .type(MediaType.TEXT_PLAIN)
                            .build()
            );
        }
    }


    // дополнительные функции
    @GET
    @Path("/by-timezone")
    public List<CityDto> getCitiesWithTimezone(@QueryParam("timezone") int timezone) {
        return cityService.loadCitiesWithTimezoneFunc(timezone);
    }

    @GET
    @Path("/min-population")
    public List<CityDto> Get_city_with_min_population() {
        return cityService.loadCityWithMinPopulation();
    }

    @GET
    @Path("/get-metters")
    public int GetMetersAboveSeaLevelCount(@QueryParam("selectNumber") int selectNumber) {
        return cityService.loadCountMetersAboveSeaLevelCount(selectNumber);
    }

    @GET
    @Path("/get-distance")
    public double GetDistanceToMaxAreaCity() {
        return cityService.loadDistanceToMaxAreaCity();
    }


}
