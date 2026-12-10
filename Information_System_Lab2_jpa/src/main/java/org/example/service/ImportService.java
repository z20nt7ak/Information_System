package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.dto.CityDto;
import org.example.dto.ImportDto;
import org.example.entity.Import;
import org.example.entity.ImportStatus;
import org.example.exception.ImportConflictsException;
import org.example.mapper.ImportMapper;
import org.example.parser.JsonImportParser;
import org.example.parser.JsonImportResult;
import org.example.repository.ImportRepository;
import org.example.utility.Retry;
import org.example.utility.TransactionSetSerializableIsolation;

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

    @Inject
    EntityManager entityManager;

    @Inject
    TransactionSetSerializableIsolation transactionSetIsolation;

    public JsonImportResult doImport(InputStream inputStream) {
        JsonImportResult result = jsonImportParser.parse(inputStream);
        return Retry.RetryTransaction(entityManager, () -> {
            transactionSetIsolation.setSerializableIsolation(entityManager);
            if (!result.hasErrorsInJson()) {
                List<CityDto> importDto = result.getCitiesFromJson();
                try {
                    cityService.addCities(importDto);
                    createHistory(ImportStatus.SUCCSESS, importDto.size());
                } catch (RuntimeException e) {
                    String errorMessage = e.getMessage();
                    result.addErrorFromJson(errorMessage);
                    createHistory(ImportStatus.FAILED, 0);
                    throw new ImportConflictsException(errorMessage, e);
                }
            } else {
                createHistory(ImportStatus.FAILED, 0);
            }
            return result;
        });
    }

    public List<ImportDto> getImportPage(int page, int size) {
        List<Import> imports = importRepository.findImportPage(page, size);
        return imports.stream().map(importMapper::toDto).collect(Collectors.toList());
    }

    public long countImports() {
        return importRepository.countImports();
    }

    public Import createHistory(ImportStatus status, Integer importedCount) {
        Import history = new Import();
        history.setImportStatus(status);
        history.setImportedCount(importedCount);
        importRepository.save(history);
        return history;
    }

}
