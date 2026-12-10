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
import org.example.entity.Human;
import org.example.exception.*;

import java.util.List;

@ApplicationScoped
public class HumanRepository {

    @Inject
    EntityManager entityManager;

    public Human save(Human human) {
        checkPassportIdUniqueInHuman(human.getPassportId(), null);
        entityManager.persist(human);
        return human;
    }

    public List<Human> findAll() {
        CriteriaBuilder criteriaBuilder= entityManager.getCriteriaBuilder();
        CriteriaQuery<Human> criteriaQuery = criteriaBuilder.createQuery(Human.class);
        criteriaQuery.select(criteriaQuery.from(Human.class));
        return entityManager.createQuery(criteriaQuery).getResultList();
    }

    public Human findHumanById(Integer id) {
        return entityManager.find(Human.class, id);
    }

    public Human update(Human human) {
        Human existingHuman = entityManager.find(Human.class, human.getId());
        Integer id = human.getId();
        if (existingHuman == null) {
            throw new ObjectInUseException("Губернатор с ID " + id + " не найден");
        }
        boolean hasChanges = false;
        if (human.getPassportId() != null && !human.getPassportId().equals(existingHuman.getPassportId())) {
            existingHuman.setPassportId(human.getPassportId());
            hasChanges = true;
        }
        if (human.getHeight() != existingHuman.getHeight()) {
            existingHuman.setHeight(human.getHeight());
            hasChanges = true;
        }
        if (!hasChanges) {
            throw new ObjectIsntChangeException("Изменений не обнаружено");
        }

        checkPassportIdUniqueInHuman(human.getPassportId(), id);
        entityManager.merge(existingHuman);
        return existingHuman;
    }


    public Human delete(Integer id) {
        Human existingHuman = entityManager.find(Human.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (existingHuman == null) {
            throw new ObjectNotFoundException("Губернатор не найден");
        }
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<City> cityCriteriaQuery = criteriaBuilder.createQuery(City.class);
        Root<City> root = cityCriteriaQuery.from(City.class);
        Predicate predicate = criteriaBuilder.equal(root.get("governor").get("id"), id);
        cityCriteriaQuery.where(predicate);
        List<City> cities = entityManager.createQuery(cityCriteriaQuery).getResultList();
        if (!cities.isEmpty()) {
            throw new ObjectInUseException("Губернатор используется в " + cities.size() + " городах и не может быть удален");
        }
        entityManager.remove(existingHuman);
        return existingHuman;
    }


    public List<Human> findHumanPage(int page, int size) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Human> humanCriteriaQuery = criteriaBuilder.createQuery(Human.class);
        humanCriteriaQuery.select(humanCriteriaQuery.from(Human.class));
        TypedQuery<Human> typedQuery = entityManager.createQuery(humanCriteriaQuery);
        typedQuery.setFirstResult((page - 1) * size);
        typedQuery.setMaxResults(size);
        return typedQuery.getResultList();
    }

    public long countHumans() {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> countCriteriaQuery = criteriaBuilder.createQuery(Long.class);
        countCriteriaQuery.select(criteriaBuilder.count(countCriteriaQuery.from(Human.class)));
        return entityManager.createQuery(countCriteriaQuery).getSingleResult();
    }

    public void checkPassportIdUniqueInHuman(Integer passportId, Integer humanId) {
        try {
            if (passportId == null) {
                return;
            }
            CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder(); // фабрика запросов
            CriteriaQuery<Human> humanCriteriaQuery = criteriaBuilder.createQuery(Human.class); // каракас запроса возвращать Human
            Root<Human> root = humanCriteriaQuery.from(Human.class); //добавляем from запрос
            Predicate predicate = criteriaBuilder.equal(root.get("passportId"), passportId); // существует ли такой passport_id
            if (humanId != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.notEqual(root.get("id"), humanId)); // исключаем из списка human
            }
            humanCriteriaQuery.where(predicate); // вешаем запрос к where
            TypedQuery<Human> humanTypedQuery = entityManager.createQuery(humanCriteriaQuery).setLockMode(LockModeType.PESSIMISTIC_WRITE);
            List<Human> results = humanTypedQuery.getResultList();
            if (!results.isEmpty()) {
                throw new ConflictException("Человек с таким passportId уже существует!");
            }
        } catch (RuntimeException e) {
            throw new PsqlParserException(e);
        }
    }

}
