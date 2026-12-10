package org.example.repository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.example.cashe.CasheLog;
import org.example.entity.City;
import org.example.entity.Coordinates;
import org.example.exception.ObjectInUseException;
import org.example.exception.ObjectIsntChangeException;
import org.example.exception.ObjectNotFoundException;

import java.util.List;


@ApplicationScoped
public class CoordinatesRepository {

    @Inject
    EntityManager entityManager;

    public Coordinates save(Coordinates coordinates) {
        entityManager.persist(coordinates);
        return coordinates;
    }

    public Coordinates update(Coordinates coordinates) {
        Coordinates existingCoordinates = entityManager.find(Coordinates.class, coordinates.getId());
        if (existingCoordinates == null) {
            throw new ObjectNotFoundException("Координаты с ID " + coordinates.getId() + " не найдены");
        }
        boolean hasChanges = false;
        if (coordinates.getX() != existingCoordinates.getX()) {
            existingCoordinates.setX(coordinates.getX());
            hasChanges = true;
        }
        if (coordinates.getY() != existingCoordinates.getY()) {
            existingCoordinates.setY(coordinates.getY());
            hasChanges = true;
        }
        if (!hasChanges) {
            throw new ObjectIsntChangeException("Изменений не обнаружено");
        }
        return existingCoordinates;
    }

    public Coordinates delete(Integer id) {

        Coordinates deleteCoordinates = entityManager.find(Coordinates.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (deleteCoordinates == null) {
            throw new ObjectNotFoundException("Координаты не найден");
        }
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<City> cityCriteriaQuery = criteriaBuilder.createQuery(City.class);
        Root<City> root = cityCriteriaQuery.from(City.class);
        Predicate predicate = criteriaBuilder.equal(root.get("coordinates").get("id"), id);
        cityCriteriaQuery.where(predicate);
        List<City> cities = entityManager.createQuery(cityCriteriaQuery).getResultList();
        if (!cities.isEmpty()) {
            throw new ObjectInUseException("Координаты используются в городе и не могут быть удалены");
        }
        entityManager.remove(deleteCoordinates);
        return deleteCoordinates;
    }

    public List<Coordinates> findCoordinatesPage(int page, int size) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Coordinates> coordinatesCriteriaQuery = criteriaBuilder.createQuery(Coordinates.class);
        coordinatesCriteriaQuery.select(coordinatesCriteriaQuery.from(Coordinates.class));
        TypedQuery<Coordinates> typedQuery = entityManager.createQuery(coordinatesCriteriaQuery);
        typedQuery.setFirstResult((page - 1) * size);
        typedQuery.setMaxResults(size);
        return typedQuery.getResultList();
    }


    public long countCoordinates() {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countCriteriaQuery = criteriaBuilder.createQuery(Long.class);
        countCriteriaQuery.select(criteriaBuilder.count(countCriteriaQuery.from(Coordinates.class)));
        return entityManager.createQuery(countCriteriaQuery).getSingleResult();
    }

    public List<Coordinates> findAll() {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Coordinates> coordinatesCriteriaQuery = criteriaBuilder.createQuery(Coordinates.class);
        coordinatesCriteriaQuery.select(coordinatesCriteriaQuery.from(Coordinates.class));
        return entityManager.createQuery(coordinatesCriteriaQuery).getResultList();
    }

    public Coordinates findCoordinatesById(Integer id) {
        return entityManager.find(Coordinates.class, id);
    }
}
