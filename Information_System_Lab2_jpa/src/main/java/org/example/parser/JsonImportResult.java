package org.example.parser;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.dto.CityDto;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JsonImportResult {
    private List<CityDto> citiesFromJson = new ArrayList<>();
    private List<String> errorsFromJson = new ArrayList<>();

    public boolean isParsingError() {
        return errorsFromJson.stream().anyMatch(error -> error.startsWith("Ошибка парсинга JSON"));
    }

    public boolean hasErrorsInJson() {
        return !errorsFromJson.isEmpty();
    }

    public void addErrorFromJson(String error) {
        errorsFromJson.add(error);
    }

    public void addCityFromJson(CityDto city) {
        citiesFromJson.add(city);
    }

    public String buildErrorMessage() {
        if (errorsFromJson.isEmpty()) {
            return "Произошла ошибка";
        }

        if (isParsingError()) {
            return "Ошибка парсинга JSON: " + errorsFromJson.get(0);
        }

        String firstError = errorsFromJson.get(0);
        if (firstError.contains("Ошибка одновременного доступа!")) {
            return firstError;
        }

        return "Ошибка валидации: " + firstError;
    }
}



