package org.example.utility;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
@ApplicationScoped
public class DataSource {
    private EntityManagerFactory entityManagerFactory;

    @Produces
    @ApplicationScoped
    public synchronized EntityManagerFactory createEntityManagerFactory() {
        if (entityManagerFactory == null || !entityManagerFactory.isOpen()) {
            Map<String, Object> props = new HashMap<>();
            props.put("jakarta.persistence.nonJtaDataSource", DataBaseInitializer.getDataSource());
            entityManagerFactory = Persistence.createEntityManagerFactory("Lab3", props);
        }
        return entityManagerFactory;
    }

    @Produces
    @RequestScoped
    public synchronized EntityManager createEntityManager() {
        return createEntityManagerFactory().createEntityManager();
    }

    public void closeEntityManager(@Disposes EntityManager entityManager) {
        if (entityManager != null && entityManager.isOpen()) {
            entityManager.close();
        }
    }

    public synchronized void closeAndBlockPool() {
        DataBaseInitializer.closeAndBlockPool();
    }

    public synchronized void openPool() {
        DataBaseInitializer.openPool();
        closeEntityManagerFactory();
        createEntityManagerFactory();
    }

    public boolean isPoolBlocked() {
        return DataBaseInitializer.isPoolBlocked();
    }

    private void closeEntityManagerFactory() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
        entityManagerFactory = null;
    }

    @PreDestroy
    private synchronized void shutdown() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
        entityManagerFactory = null;
    }
}


