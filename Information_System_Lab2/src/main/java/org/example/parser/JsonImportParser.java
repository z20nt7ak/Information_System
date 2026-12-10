package org.example.parser;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.example.dto.CityDto;
import java.io.InputStream;
import java.util.Set;

@ApplicationScoped
public class JsonImportParser {
    @Inject
    Validator validator;
    public JsonImportResult parse(InputStream inputStream) {
        Jsonb jsonb = JsonbBuilder.create();
        JsonImportResult result = new JsonImportResult();
        CityDto[] cityDtoArray;
        try {
            cityDtoArray = jsonb.fromJson(inputStream, CityDto[].class);
        } catch (JsonbException e) {
            result.addErrorFromJson("Ошибка парсинга JSON" + e.getMessage());
            return result;
        }  catch (Exception e) {
        result.addErrorFromJson("Ошибка парсинга JSON" + e.getMessage());
        return result;
        }
        if (cityDtoArray == null || cityDtoArray.length == 0) {
            result.addErrorFromJson("Файл не содержит данных для импорта");
            return result;
        }

        for (int i = 0; i < cityDtoArray.length; i++) {
            CityDto city = cityDtoArray[i];
            int cityNumber = i + 1;
            Set<ConstraintViolation<CityDto>> сityErrors = validator.validate(city);
            if (сityErrors.isEmpty()) {
                result.addCityFromJson(city);
            } else {
                String line = "Город в файле под номером " + cityNumber + ": ";
                for (ConstraintViolation<CityDto> v : сityErrors) {
                    result.addErrorFromJson(line + v.getPropertyPath() + " — " + v.getMessage());
                }
            }
        }
        return result;
    }
}

