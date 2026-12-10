package org.example.controller;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.dto.ImportDto;
import org.example.parser.JsonImportResult;
import org.example.service.ImportService;
import org.example.utility.WebSocket;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import java.util.List;
import java.util.Map;

@Path("/imports")
@RequestScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ImportController {

    @Inject
    ImportService importService;

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response importCitiesFromFile(MultipartFormDataInput input) {
        try {
            JsonImportResult result = importService.doImport(input);
            if (result.hasErrorsInJson()) {
                String errorMessage = result.buildErrorMessage();
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(errorMessage)
                        .type(MediaType.TEXT_PLAIN)
                        .build();
            }
            WebSocket.broadcast("cities_imported");
            return Response.ok().build();
        } catch (Exception e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", "Ошибка при импорте файла: " + e.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("/history")
    public Response getAllImports(@QueryParam("page") int page, @QueryParam("size") int size) {
        List<ImportDto> content = importService.getImportPage(page, size);
        long imports = importService.countImports();
        return Response.ok().entity(Map.of("content", content, "page", page, "size", size, "total", imports)).build();
    }

    @GET
    @Path("/{id}/file")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadImportFile(@PathParam("id") Integer id) {
        try {
            byte[] fileContent = importService.getImportFile(id);
            return Response.ok(fileContent)
                    .header("Content-Disposition", "attachment; filename=\"import_" + id + ".json\"")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
}
