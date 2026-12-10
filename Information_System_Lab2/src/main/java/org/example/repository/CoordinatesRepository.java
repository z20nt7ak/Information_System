package org.example.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.persistence.expressions.Expression;
import org.eclipse.persistence.expressions.ExpressionBuilder;
import org.eclipse.persistence.queries.ObjectBuildingQuery;
import org.eclipse.persistence.queries.ReadObjectQuery;
import org.eclipse.persistence.sessions.DatabaseSession;
import org.eclipse.persistence.sessions.UnitOfWork;
import org.example.entity.City;
import org.example.entity.Coordinates;
import org.example.exception.ObjectInUseException;
import org.example.exception.ObjectIsntChangeException;
import org.example.exception.ObjectNotFoundException;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class CoordinatesRepository {
    @Inject
    DatabaseSession databaseSession;

    public Coordinates save(Coordinates coordinates) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        try {
            unitOfWork.beginEarlyTransaction();
            Coordinates savedCoords = (Coordinates) unitOfWork.registerNewObject(coordinates);
            unitOfWork.commit();
            return savedCoords;
        } finally {
            unitOfWork.release();
        }
    }

    public Coordinates update(Coordinates coordinates) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        try {
            unitOfWork.beginEarlyTransaction();
            ExpressionBuilder builder = new ExpressionBuilder();
            Expression expr = builder.get("id").equal(coordinates.getId());
            Coordinates existingCoordinates = (Coordinates) unitOfWork.readObject(Coordinates.class, expr);
            if (existingCoordinates == null) {
                throw new ObjectNotFoundException("Координаты с ID " + coordinates.getId() + " не найдены");
            }
            if (!unitOfWork.hasChanges()) {
                throw new ObjectIsntChangeException("Изменений не обнаружено");
            }
            existingCoordinates.setX(coordinates.getX());
            existingCoordinates.setY(coordinates.getY());
            unitOfWork.commit();
            return existingCoordinates;
        } finally {
            unitOfWork.release();
        }
    }

    public Coordinates delete(Integer id) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        try {
            unitOfWork.beginEarlyTransaction();
            ReadObjectQuery query = new ReadObjectQuery(Coordinates.class);
            query.setSelectionCriteria(new ExpressionBuilder().get("id").equal(id));
            query.setLockMode(ObjectBuildingQuery.LOCK);
            Coordinates deleteCoordinates = (Coordinates) unitOfWork.executeQuery(query);
            if (deleteCoordinates == null) {
                throw new ObjectNotFoundException("Координаты не найден");
            }
            ExpressionBuilder builder = new ExpressionBuilder();
            Expression expr = builder.get("coordinates").get("id").equal(id);
            List<?> cities = unitOfWork.readAllObjects(City.class, expr);
            if (!cities.isEmpty()) {
                throw new ObjectInUseException("Координаты используются в городе и не могут быть удалены");
            }
            unitOfWork.deleteObject(deleteCoordinates);
            unitOfWork.commit();
            return deleteCoordinates;
        } finally {
            unitOfWork.release();
        }
    }

    public List<Coordinates> findCoordinatesPage(int page, int size) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        int filter = (page - 1) * size;
        List<Coordinates> allCoordinates = unitOfWork.readAllObjects(Coordinates.class);
        List<Coordinates> result = allCoordinates.stream().skip(filter).limit(size).collect(Collectors.toList());
        return result;
    }


    public long countCoordinates() {
        List<Coordinates> all = (List<Coordinates>) databaseSession.readAllObjects(Coordinates.class);
        return all.size();
    }

    public List<Coordinates> findAll() {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        return (List<Coordinates>) unitOfWork.readAllObjects(Coordinates.class);
    }

    public Coordinates findById(Integer id) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        Expression expression = new ExpressionBuilder().get("id").equal(id);
        return (Coordinates) unitOfWork.readObject(Coordinates.class, expression);
    }
}
