package org.example.controller;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.dto.ImportDto;
import org.example.parser.JsonImportResult;
import org.example.service.ImportService;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import java.io.InputStream;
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
            Map<String, List<InputPart>> formDataMap = input.getFormDataMap();
            List<InputPart> inputParts = formDataMap.get("file");
            if (inputParts == null || inputParts.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Файл не был загружен"))
                        .build();
            }
            InputPart inputPart = inputParts.get(0);
            InputStream fileInputStream = inputPart.getBody(InputStream.class, null);

            if (fileInputStream == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", "Не удалось прочитать файл"))
                        .build();
            }

            JsonImportResult result = importService.doImport(fileInputStream);
            if (result.hasErrorsInJson()) {
                String errorType = result.isParsingError() ? "Ошибка парсинга JSON" : "Ошибки валидации";
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(Map.of("error", errorType, "errors", result.getErrorsFromJson()))
                        .build();
            }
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
}
