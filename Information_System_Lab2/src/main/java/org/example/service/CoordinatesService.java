package org.example.service;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.example.dto.CoordinatesDto;
import org.example.dto.HumanDto;
import org.example.entity.Coordinates;
import org.example.entity.Human;
import org.example.mapper.CoordinatesMapper;
import org.example.repository.CoordinatesRepository;
import java.util.List;
import java.util.stream.Collectors;


@RequestScoped
public class CoordinatesService {
    @Inject
    private CoordinatesRepository coordinatesRepository; // бд
    @Inject
    private CoordinatesMapper coordinatesMapper;

    public CoordinatesDto addCoordinates(CoordinatesDto coordinatesDto) {
        Coordinates coordinates = coordinatesMapper.toEntity(coordinatesDto);
        coordinatesRepository.save(coordinates);
        return coordinatesDto ;
    }

    public List<CoordinatesDto> loadAllCoordinates() {
        List<Coordinates> coordinates = coordinatesRepository.findAll();
        return coordinates.stream().map(coordinatesMapper::toDto).collect(Collectors.toList());
    }

    public CoordinatesDto updateCoordinates(Integer id, CoordinatesDto coordinatesDto) {
        Coordinates coordinates = coordinatesMapper.toEntity(coordinatesDto);
        coordinates.setId(id);
        Coordinates updatedCoordinates = coordinatesRepository.update(coordinates);
        return coordinatesMapper.toDto(updatedCoordinates);
    }

    public void deleteCoordinates(Integer id) {
        coordinatesRepository.delete(id);
    }
    public List<CoordinatesDto> getCoordinatesPage(int page, int size) {
        List<Coordinates> coordinates = coordinatesRepository.findCoordinatesPage(page, size);
        return coordinates.stream().map(coordinatesMapper::toDto).collect(Collectors.toList());
    }

    public long countCoordinates() {
        return coordinatesRepository.countCoordinates();
    }

}
