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
import org.example.entity.Human;
import org.example.exception.ConflictException;
import org.example.exception.ObjectInUseException;
import org.example.exception.ObjectIsntChangeException;
import org.example.exception.ObjectNotFoundException;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class HumanRepository {
    @Inject
    DatabaseSession databaseSession;

    public Human save(Human human) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        try {
            unitOfWork.beginEarlyTransaction();
            checkPassportIdUniqueInHuman(unitOfWork, human.getPassportId(),null);
            Human persiеtedHuman = (Human) unitOfWork.registerNewObject(human);
            unitOfWork.commit();
            return persiеtedHuman;
        } finally {
            unitOfWork.release();
        }
    }

    public List<Human> findAll() {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        return (List<Human>) unitOfWork.readAllObjects(Human.class);
    }

    public Human findById(Integer id) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        Expression expression = new ExpressionBuilder().get("id").equal(id);
        return (Human) unitOfWork.readObject(Human.class, expression);
    }

    public Human update(Integer id, Human human) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        ExpressionBuilder builder = new ExpressionBuilder();
        Expression expr = builder.get("id").equal(id);
        Human existingHuman = (Human) unitOfWork.readObject(Human.class, expr);
        if (existingHuman == null) {
            unitOfWork.release();
            throw new ObjectInUseException("Губернатор с ID " + id + " не найден");
        }
        if (human.getPassportId() != null) {
            existingHuman.setPassportId(human.getPassportId());
        }
        if (!unitOfWork.hasChanges()) {
            throw new ObjectIsntChangeException("Изменений не обнаружено");
        }
        existingHuman.setHeight(human.getHeight());
        checkPassportIdUniqueInHuman(unitOfWork, human.getPassportId(),id);
        unitOfWork.commit();
        return existingHuman;
    }


    public Human delete(Integer id) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        try {
            unitOfWork.beginEarlyTransaction();
            ReadObjectQuery query = new ReadObjectQuery(Human.class);
            query.setSelectionCriteria(new ExpressionBuilder().get("id").equal(id));
            query.setLockMode(ObjectBuildingQuery.LOCK);
            Human existingHuman = (Human) unitOfWork.executeQuery(query);
            if (existingHuman == null) {
                throw new ObjectNotFoundException("Губернатор не найден");
            }
            ExpressionBuilder humanBuilder = new ExpressionBuilder();
            Expression humanExpr = humanBuilder.get("governor").get("id").equal(id);
            List<City> cities = unitOfWork.readAllObjects(City.class, humanExpr);
            if (!cities.isEmpty()) {
                throw new ObjectInUseException("Губернатор используется в " + cities.size() + " городах и не может быть удален");
            }
            unitOfWork.deleteObject(existingHuman);
            unitOfWork.commit();
            return existingHuman;
        } finally {
            unitOfWork.release();
        }
    }

    public List<Human> findHumanPage(int page, int size) {
        UnitOfWork unitOfWork = databaseSession.acquireUnitOfWork();
        int filter = (page - 1) * size;
        List<Human> allHumans = unitOfWork.readAllObjects(Human.class);
        List<Human> result = allHumans.stream().skip(filter).limit(size).collect(Collectors.toList());
        return result;
    }

    public long countHumans() {
        List<Human> all = (List<Human>) databaseSession.readAllObjects(Human.class);
        return all.size();
    }

    public void checkPassportIdUniqueInHuman(UnitOfWork unitOfWork, Integer passportId, Integer humanId) {
        if (passportId == null) {
            return;
        }
        ExpressionBuilder builder = new ExpressionBuilder();
        Expression expr = builder.get("passportId").equal(passportId);
        if (humanId != null) {
            expr = expr.and(builder.get("id").notEqual(humanId));
        }
        Human existingHuman = (Human) unitOfWork.readObject(Human.class, expr);
        if (existingHuman != null) {
            throw new ConflictException("Человек с таким passportId уже существует!");
        }
    }
}
