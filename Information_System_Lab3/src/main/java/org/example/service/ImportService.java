package org.example.service;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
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
import org.example.twopctransaction.DatabaseParticipant;
import org.example.twopctransaction.MinioParticipant;
import org.example.twopctransaction.TwoPhaseCommit;
import org.example.twopctransaction.TwoPhaseCommitCoordinator;
import org.example.utility.TransactionSetSerializableIsolation;
import org.example.utility.TwoPhaseCommitRetry;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
    MinioService minioService;

    @Inject
    TransactionSetSerializableIsolation transactionSetIsolation;

    @Inject
    TwoPhaseCommitCoordinator twoPhaseCommitCoordinator;

    @Inject
    Instance<DatabaseParticipant> databaseParticipantInstance;

    @Inject
    Instance<MinioParticipant> minioParticipantInstance;

    public JsonImportResult doImport(MultipartFormDataInput input) {
        byte[] fileContent = extractFileContent(input);
        InputStream inputStream = new ByteArrayInputStream(fileContent);
        JsonImportResult result = jsonImportParser.parse(inputStream);
        return executeImportWithRetry(fileContent, result);
    }

    private JsonImportResult executeImportWithRetry(byte[] fileContent, JsonImportResult result) {
        return TwoPhaseCommitRetry.execute(() -> {
            String fileKey = generateFileName();
            JsonImportResult[] resultHolder = new JsonImportResult[1];
            DatabaseParticipant databaseParticipant = databaseParticipantInstance.get();
            MinioParticipant minioParticipant = minioParticipantInstance.get();
            minioParticipant.setMinioOperation(fileKey, fileContent);
            databaseParticipant.setOperation(() -> {
                transactionSetIsolation.setSerializableIsolation(entityManager);
                if (!result.hasErrorsInJson()) {
                    List<CityDto> importDto = result.getCitiesFromJson();
                    try {
                        cityService.addCities(importDto);
                        createHistory(ImportStatus.SUCCSESS, importDto.size(), fileKey);
                    } catch (RuntimeException e) {
                        String errorMessage = e.getMessage();
                        result.addErrorFromJson(errorMessage);
                        createHistory(ImportStatus.FAILED, 0, fileKey);
                        throw new ImportConflictsException(errorMessage, e);
                    }
                } else {
                    createHistory(ImportStatus.FAILED, 0, fileKey);
                }
                resultHolder[0] = result;
                return null;
            });
            List<TwoPhaseCommit> participants = new ArrayList<>();
            participants.add(databaseParticipant);
            participants.add(minioParticipant);
            try {
                twoPhaseCommitCoordinator.execute(participants);
                return resultHolder[0];
            } catch (Exception e) {
                throw new RuntimeException("Ошибка при двухфазном коммите импорта: " + e.getMessage(), e);
            }
        });
    }

    public List<ImportDto> getImportPage(int page, int size) {
        List<Import> imports = importRepository.findImportPage(page, size);
        return imports.stream().map(importMapper::toDto).collect(Collectors.toList());
    }

    public long countImports() {
        return importRepository.countImports();
    }

    public Import createHistory(ImportStatus status, Integer importedCount, String fileKey) {
        Import history = new Import();
        history.setImportStatus(status);
        history.setImportedCount(importedCount);
        history.setFileKey(fileKey);
        importRepository.save(history);
        return history;
    }

    public byte[] getImportFile(Integer importId) throws Exception {
        Import importRecord = importRepository.findById(importId);
        if (importRecord == null) {
            throw new RuntimeException("Импорт с ID " + importId + " не найден");
        }

        String fileKey = importRecord.getFileKey();
        if (fileKey == null || fileKey.isEmpty()) {
            throw new RuntimeException("Файл для импорта с ID " + importId + " не найден");
        }
        return minioService.get(fileKey);
    }

    private String generateFileName() {
        return "import-" + UUID.randomUUID() + ".json";
    }

    private byte[] extractFileContent(MultipartFormDataInput input) {
        Map<String, List<InputPart>> formDataMap = input.getFormDataMap();
        List<InputPart> inputParts = formDataMap.get("file");
        if (inputParts == null || inputParts.isEmpty()) {
            throw new IllegalArgumentException("Файл не был загружен");
        }

        InputPart inputPart = inputParts.get(0);
        InputStream fileInputStream;
        try {
            fileInputStream = inputPart.getBody(InputStream.class, null);
        } catch (IOException e) {
            throw new IllegalArgumentException("Не удалось прочитать файл", e);
        }

        if (fileInputStream == null) {
            throw new IllegalArgumentException("Не удалось прочитать файл");
        }

        try {
            return readInputStreamToBytes(fileInputStream);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении файла", e);
        }
    }

    private byte[] readInputStreamToBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[8192];
        int nRead;
        while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        return buffer.toByteArray();
    }

}
