package org.example.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.cashe.CasheManager;

import java.util.HashMap;
import java.util.Map;

@Path("/cache")
@Produces(MediaType.APPLICATION_JSON)
public class CasheController {

    @Inject
    private CasheManager cacheStatisticsManager;

    @GET
    @Path("/statistics/status")
    public Response getStatisticsStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("statisticsLoggingEnabled", cacheStatisticsManager.isStatisticsLoggingEnabled());
        return Response.ok(response).build();
    }

    @POST
    @Path("/statistics/enable")
    public Response enableStatistics() {
        cacheStatisticsManager.enableStatisticsLogging();

        Map<String, Object> response = new HashMap<>();
        response.put("сообщение", "Infinispan статистика включена");
        response.put("статус", "включен");
        return Response.ok(response).build();
    }

    @POST
    @Path("/statistics/disable")
    public Response disableStatistics() {
        cacheStatisticsManager.disableStatisticsLogging();
        Map<String, Object> response = new HashMap<>();
        response.put("сообщение", "Infinispan статистика выключена");
        response.put("статус", "выключен");
        return Response.ok(response).build();
    }
}
