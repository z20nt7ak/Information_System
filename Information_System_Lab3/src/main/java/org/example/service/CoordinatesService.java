package org.example.service;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.dto.CoordinatesDto;
import org.example.entity.Coordinates;
import org.example.mapper.CoordinatesMapper;
import org.example.repository.CoordinatesRepository;
import org.example.utility.Retry;
import org.example.utility.TransactionSetSerializableIsolation;
import java.util.List;
import java.util.stream.Collectors;


@RequestScoped
public class CoordinatesService {
    @Inject
    private CoordinatesRepository coordinatesRepository;
    @Inject
    private CoordinatesMapper coordinatesMapper;
    @Inject
    private EntityManager entityManager;
    @Inject
    TransactionSetSerializableIsolation transactionIsolationLevel;

    public CoordinatesDto addCoordinates(CoordinatesDto coordinatesDto) {
        return Retry.RetryTransaction(entityManager, () -> {
            transactionIsolationLevel.setSerializableIsolation(entityManager);
            Coordinates coordinates = coordinatesMapper.toEntity(coordinatesDto);
            coordinatesRepository.save(coordinates);
            return coordinatesDto;
        });
    }

    public CoordinatesDto modifyCoordinates(CoordinatesDto coordinatesDto) {
        return Retry.RetryTransaction(entityManager, () -> {
        transactionIsolationLevel.setSerializableIsolation(entityManager);
        Coordinates coordinates = coordinatesMapper.toEntity(coordinatesDto);
        coordinatesRepository.update(coordinates);
        return coordinatesDto;
        });
    }

    public Integer deleteCoordinates(Integer id) {
        return Retry.RetryTransaction(entityManager, () -> {
        transactionIsolationLevel.setSerializableIsolation(entityManager);
        coordinatesRepository.delete(id);
        return id;
        });
    }

    public List<CoordinatesDto> loadAllCoordinates() {
        List<Coordinates> coordinates = coordinatesRepository.findAll();
        return coordinates.stream().map(coordinatesMapper::toDto).collect(Collectors.toList());
    }


    public List<CoordinatesDto> getCoordinatesPage(int page, int size) {
        List<Coordinates> coordinates = coordinatesRepository.findCoordinatesPage(page, size);
        return coordinates.stream().map(coordinatesMapper::toDto).collect(Collectors.toList());
    }

    public long countCoordinates() {
        return coordinatesRepository.countCoordinates();
    }
}
