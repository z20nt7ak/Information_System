package org.example.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.*;

@Getter
@Setter

public class HumanDto {
    private Integer id;
    @Min(1)
    private Integer passportId;
    @DecimalMin(value = "0.0001", inclusive = false)
    private double height;
}
