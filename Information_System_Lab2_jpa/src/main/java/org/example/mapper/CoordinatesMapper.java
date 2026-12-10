package org.example.mapper;
import jakarta.enterprise.context.ApplicationScoped;
import org.example.dto.CoordinatesDto;
import org.example.entity.Coordinates;

@ApplicationScoped
public class CoordinatesMapper {

    public Coordinates toEntity(CoordinatesDto coordinatesDto) {
        Coordinates coordinates = new Coordinates();
        coordinates.setId(coordinatesDto.getId());
        coordinates.setX(coordinatesDto.getX());
        coordinates.setY(coordinatesDto.getY());
        return coordinates;
    }

    public CoordinatesDto toDto(Coordinates coordinates) {
        CoordinatesDto coordinatesDto = new CoordinatesDto();
        coordinatesDto.setId(coordinates.getId());
        coordinatesDto.setX(coordinates.getX());
        coordinatesDto.setY(coordinates.getY());
        return coordinatesDto;
    }
}
