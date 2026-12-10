package org.example.mapper;


import jakarta.enterprise.context.ApplicationScoped;
import org.example.dto.ImportDto;
import org.example.dto.ImportStatusDto;
import org.example.entity.Import;

@ApplicationScoped
public class ImportMapper {

    public ImportDto toDto(Import history) {
        ImportDto dto = new ImportDto();
        dto.setId(history.getId());
        dto.setImportedCount(history.getImportedCount());

        ImportStatusDto statusDto = new ImportStatusDto();
        statusDto.setImportStatus(history.getImportStatus().toString());
        dto.setImportStatus(statusDto);
        return dto;
    }
}
