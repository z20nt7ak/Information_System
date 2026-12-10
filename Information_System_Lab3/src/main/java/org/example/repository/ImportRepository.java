package org.example.repository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import org.example.entity.Import;
import java.util.List;



@ApplicationScoped
public class ImportRepository {
    @Inject
    EntityManager entityManager;

    public Import save(Import anImport) {
        entityManager.persist(anImport);
        return anImport;
    }

    public Import findById(Integer id) {
        return entityManager.find(Import.class, id);
    }

    public List<Import> findImportPage(int page, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Import> query = cb.createQuery(Import.class);
        query.select(query.from(Import.class));
        TypedQuery<Import> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((page - 1) * size);
        typedQuery.setMaxResults(size);
        return typedQuery.getResultList();
    }

    public long countImports() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        query.select(cb.count(query.from(Import.class)));
        return entityManager.createQuery(query).getSingleResult();
    }
}
