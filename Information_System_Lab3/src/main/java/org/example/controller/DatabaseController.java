package org.example.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.utility.DataSource;

import java.util.HashMap;
import java.util.Map;

@Path("/database")
@Produces(MediaType.APPLICATION_JSON)
public class DatabaseController {

    @Inject
    private DataSource dataSource;

    @POST
    @Path("/pool/close")
    public Response closePool() {
        dataSource.closeAndBlockPool();
        Map<String, Object> response = new HashMap<>();
        response.put("статус", "заблокирован");
        response.put("сообщение", "Connnection Pool заблокирован!");
        return Response.ok(response).build();
    }

    @POST
    @Path("/pool/open")
    public Response openPool() {
        dataSource.openPool();
        Map<String, Object> response = new HashMap<>();
        response.put("статус", "открыт");
        response.put("сообщение", "Connnection Pool был успешно открыт!");
        return Response.ok(response).build();
    }

    @GET
    @Path("/pool/status")
    public Response status() {
        Map<String, Object> response = new HashMap<>();
        response.put("статус", dataSource.isPoolBlocked());
        return Response.ok(response).build();
    }
}
