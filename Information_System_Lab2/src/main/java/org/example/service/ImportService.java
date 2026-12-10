package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.example.dto.CityDto;
import org.example.dto.ImportDto;
import org.example.entity.Import;
import org.example.entity.ImportStatus;
import org.example.mapper.ImportMapper;
import org.example.parser.JsonImportParser;
import org.example.parser.JsonImportResult;
import org.example.repository.ImportRepository;


import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ImportService {
    @Inject
    JsonImportParser jsonImportParser;
    @Inject
    CityService cityService;

    @Inject
    ImportMapper importMapper;

    @Inject
    ImportRepository importRepository;

    public JsonImportResult doImport(InputStream inputStream) {
        JsonImportResult result = jsonImportParser.parse(inputStream);
        if (!result.hasErrorsInJson()) {
            List<CityDto> importDto = result.getCitiesFromJson();
            try {
                cityService.addCities(importDto);
                createHistory(ImportStatus.SUCCSESS, importDto.size());
            } catch (IllegalArgumentException e) {
                result.addErrorFromJson(e.getMessage());
                createHistory(ImportStatus.FAILED, 0);
            }
        } else {
            createHistory(ImportStatus.FAILED, 0);
        }
        return result;
    }

    public Import createHistory(ImportStatus status, Integer importedCount) {
        Import history = new Import();
        history.setImportStatus(status);
        history.setImportedCount(importedCount);
        importRepository.save(history);
        return history;
    }

    public List<ImportDto> getImportPage(int page, int size) {
        List<Import> imports = importRepository.findImportPage(page, size);
        return imports.stream().map(importMapper::toDto).collect(Collectors.toList());
    }

    public long countImports() {
        return importRepository.countImports();
    }
}
