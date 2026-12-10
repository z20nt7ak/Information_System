package org.example.repository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.example.cashe.CasheLog;
import org.example.entity.City;
import org.example.entity.Climate;
import org.example.entity.Coordinates;
import org.example.entity.Human;
import org.example.exception.*;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;


@ApplicationScoped
public class CityRepository {

    @Inject
    EntityManager entityManager;

    @Inject
    HumanRepository humanRepository;

    @Inject
    CoordinatesRepository coordinatesRepository;


    public City save(City city) {
        checkAttractivenessRankUnique(city.getAttractivenessRank(), null);
        if (city.getGovernor() != null) {
            Integer passportId = city.getGovernor().getPassportId();
            humanRepository.checkPassportIdUniqueInHuman(passportId, null);
        }
        if (city.getCoordinates() != null && city.getCoordinates().getId() != null) {
            Coordinates existCoords = coordinatesRepository.findCoordinatesById(city.getCoordinates().getId());
            city.setCoordinates(existCoords);
        } else if (city.getCoordinates() != null) {
            entityManager.persist(city.getCoordinates());
        }
        if (city.getGovernor() != null && city.getGovernor().getId() != null) {
            Human existHuman = humanRepository.findHumanById(city.getGovernor().getId());
            city.setGovernor(existHuman);
        } else if (city.getGovernor() != null) {
            entityManager.persist(city.getGovernor());
        }
        entityManager.persist(city);
        return city;
    }


    public List<City> saveAll(List<City> cities) {
        if (cities == null || cities.isEmpty()) {
            return new ArrayList<>();
        }
        List<City> persistedCities = new ArrayList<>(cities.size());
        for (City city : cities) {
            checkAttractivenessRankUnique(city.getAttractivenessRank(), null);
            if (city.getGovernor() != null) {
                Integer passportId = city.getGovernor().getPassportId();
                humanRepository.checkPassportIdUniqueInHuman(passportId, null);
            }

            if (city.getCoordinates() != null && city.getCoordinates().getId() != null) {
                Coordinates existCoords = coordinatesRepository.findCoordinatesById(city.getCoordinates().getId());
                city.setCoordinates(existCoords);
            } else if (city.getCoordinates() != null) {
                entityManager.persist(city.getCoordinates());
            }
            if (city.getGovernor() != null && city.getGovernor().getId() != null) {
                Human existHuman = humanRepository.findHumanById(city.getGovernor().getId());
                city.setGovernor(existHuman);
            } else if (city.getGovernor() != null) {
                entityManager.persist(city.getGovernor());
            }
            entityManager.persist(city);
            persistedCities.add(city);
        }
        return persistedCities;
    }

    public City update(City city) {
        if (city == null || city.getId() == null) {
            throw new ObjectNotFoundException("Город не найден");
        }
        City existingCity = findCityById(city.getId());
        if (existingCity == null) {
            throw new ObjectNotFoundException("Город не найден");
        }
        if (city.getCoordinates() != null) {
            Integer coordinatesId = city.getCoordinates().getId();
            if (coordinatesId != null) {
                Coordinates coordinates = coordinatesRepository.findCoordinatesById(coordinatesId);
                existingCity.setCoordinates(coordinates);
            }
        }
        if (city.getGovernor() != null) {
            Integer governorId = city.getGovernor().getId();
            if (governorId != null) {
                Human existingGov = humanRepository.findHumanById(governorId);
                existingCity.setGovernor(existingGov);
            } else {
                existingCity.setGovernor(null);
            }
        } else {
            existingCity.setGovernor(null);
        }
        existingCity.setName(city.getName());
        existingCity.setArea(city.getArea());
        existingCity.setPopulation(city.getPopulation());
        existingCity.setEstablishmentDate(city.getEstablishmentDate());
        existingCity.setCapital(city.isCapital());
        existingCity.setMetersAboveSeaLevel(city.getMetersAboveSeaLevel());
        existingCity.setTimezone(city.getTimezone());
        existingCity.setAgglomeration(city.getAgglomeration());
        existingCity.setAttractivenessRank(city.getAttractivenessRank());
        checkAttractivenessRankUnique(city.getAttractivenessRank(), city.getId());
        existingCity.setClimate(city.getClimate());
        return existingCity;
    }

    public City findCityById(Integer id) {
        return entityManager.find(City.class, id);
    }


    public City delete(Integer id) {
        City deletecity = findCityById(id);
        if (deletecity == null) {
            throw new ObjectNotFoundException("Город не найден");
        }
        Coordinates coordinates = deletecity.getCoordinates();
        if (coordinates != null) {
            CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
            CriteriaQuery<City> cityCriteriaQuery = criteriaBuilder.createQuery(City.class);
            Root<City> root = cityCriteriaQuery.from(City.class);
            Predicate predicate = criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("coordinates").get("id"), coordinates.getId()),
                    criteriaBuilder.notEqual(root.get("id"), deletecity.getId())
            );
            cityCriteriaQuery.where(predicate);
            List<City> cities = entityManager.createQuery(cityCriteriaQuery).getResultList();
            if (!cities.isEmpty()) {
                throw new ObjectInUseException("Coordinates используются другим городом!");
            }
        }
        Human governor = deletecity.getGovernor();
        if (governor != null) {
            CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
            CriteriaQuery<City> cityCriteriaQuery = criteriaBuilder.createQuery(City.class);
            Root<City> root = cityCriteriaQuery.from(City.class);
            Predicate predicate = criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("governor").get("id"), governor.getId()),
                    criteriaBuilder.notEqual(root.get("id"), deletecity.getId())
            );
            cityCriteriaQuery.where(predicate);
            List<City> cities = entityManager.createQuery(cityCriteriaQuery).getResultList();
            if (!cities.isEmpty()) {
                throw new ObjectInUseException("Governor используются другим городом!");
            }
        }
        if (governor != null) {
            entityManager.remove(governor);
        }
        entityManager.remove(deletecity);
        return deletecity;
    }

    private void checkAttractivenessRankUnique(Integer attractivenessRank, Integer cityId) {
        try {
            if (attractivenessRank == null) {
                return;
            }
            CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
            CriteriaQuery<City> cityCriteriaQuery = criteriaBuilder.createQuery(City.class);
            Root<City> root = cityCriteriaQuery.from(City.class);
            Predicate predicate = criteriaBuilder.equal(root.get("attractivenessRank"), attractivenessRank);
            if (cityId != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.notEqual(root.get("id"), cityId));
            }
            cityCriteriaQuery.where(predicate);
            TypedQuery<City> cityTypedQuery = entityManager.createQuery(cityCriteriaQuery).setLockMode(LockModeType.PESSIMISTIC_WRITE);
            List<City> results = cityTypedQuery.getResultList();
            if (!results.isEmpty()) {
                throw new ConflictException("Город с таким attractivenessRank уже существует!");
            }
        }catch (RuntimeException e) {
            throw new PsqlParserException(e);
        }
    }

    public List<City> findCityPage(int page, int size) {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<City> cityCriteriaQuery = criteriaBuilder.createQuery(City.class);
        Root<City> root = cityCriteriaQuery.from(City.class);
        cityCriteriaQuery.select(root);
        cityCriteriaQuery.orderBy(criteriaBuilder.asc(root.get("id")));
        TypedQuery<City> typedQuery = entityManager.createQuery(cityCriteriaQuery);
        typedQuery.setFirstResult((page - 1) * size);
        typedQuery.setMaxResults(size);
        return typedQuery.getResultList();
    }

    public long countCites() {
        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cityCriteriaQuery = criteriaBuilder.createQuery(Long.class);
        cityCriteriaQuery.select(criteriaBuilder.count(cityCriteriaQuery.from(City.class)));
        return entityManager.createQuery(cityCriteriaQuery).getSingleResult();
    }


    // Дополнительный функционал
    public List<City> findCitiesBySql(String sql) {
        Query nativeQuery = entityManager.createNativeQuery(sql);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = nativeQuery.getResultList();
        List<City> result = new ArrayList<>();
        for (Object[] row : rows) {
            City city = new City();
            city.setId((Integer) row[0]);
            city.setName((String) row[1]);
            Integer coordinatesId = (Integer) row[2];
            if (coordinatesId != null) {
                Coordinates coordinates = coordinatesRepository.findCoordinatesById(coordinatesId);
                city.setCoordinates(coordinates);
            } else {
                city.setCoordinates(null);
            }
            Timestamp ts = (Timestamp) row[3];
            if (ts != null) {
                ZonedDateTime zdt = ts.toLocalDateTime().atZone(ZoneId.systemDefault());
                city.setCreationDate(zdt);
            }
            city.setArea((Double) row[4]);
            city.setPopulation(((Number) row[5]).intValue());
            if (row[6] != null) {
                city.setEstablishmentDate(((Timestamp) row[6]).toLocalDateTime().toLocalDate());
            }
            city.setCapital((Boolean) row[7]);
            city.setMetersAboveSeaLevel((Integer) row[8]);
            city.setTimezone((Integer) row[9]);
            if (row[10] != null) {
                city.setAgglomeration(((Number) row[10]).floatValue());
            }
            if (row[11] != null) {
                city.setAttractivenessRank(((Number) row[11]).intValue());
            }
            if (row[12] != null) {
                city.setClimate(Climate.valueOf((String) row[12]));
            }
            Integer governorId = (Integer) row[13];
            if (governorId != null) {
                Human gov = humanRepository.findHumanById(governorId);
                city.setGovernor(gov);
            } else {
                city.setGovernor(null);
            }
            result.add(city);
        }
        return result;
    }

    public List<City> findCitiesWithTimezoneFunc(int timezone) {
        String sql = "SELECT * FROM get_cities_with_timezone(" + timezone + ")";
        return findCitiesBySql(sql);
    }

    public List<City> findCityWithMinPopulation() {
        String sql = "SELECT * FROM get_city_with_min_population()";
        return findCitiesBySql(sql);
    }

    public int countMetersAboveSeaLevel(int selectNumber) {
        String sql = "SELECT metersAboveSeaLevel(" + selectNumber + ")";
        Query nativeQuery = entityManager.createNativeQuery(sql);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = nativeQuery.getResultList();
        if (rows != null && !rows.isEmpty()) {
            Object result = rows.get(0);
            if (result instanceof Object[]) {
                Object[] row = (Object[]) result;
                if (row.length > 0 && row[0] instanceof Number) {
                    return ((Number) row[0]).intValue();
                }
            } else if (result instanceof Number) {
                return ((Number) result).intValue();
            }
        }
        return 0;
    }

    public double findDistanceToMaxAreaCity() {
        String sql = "SELECT get_distance_to_max_area_city()";
        Query nativeQuery = entityManager.createNativeQuery(sql);
        @SuppressWarnings("unchecked")
        List<Object> rows = nativeQuery.getResultList();
        if (rows != null && !rows.isEmpty()) {
            Object result = rows.get(0);
            if (result instanceof Number) {
                return ((Number) result).doubleValue();
            }
        }
        return 0.0;
    }
}

