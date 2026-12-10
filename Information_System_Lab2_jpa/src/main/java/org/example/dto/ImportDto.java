package org.example.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class ImportDto {
    private Integer id;
    private ImportStatusDto importStatus;
    private Integer importedCount;
}
