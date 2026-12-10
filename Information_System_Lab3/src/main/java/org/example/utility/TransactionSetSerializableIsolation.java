package org.example.utility;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class TransactionSetSerializableIsolation {
    public void setSerializableIsolation(EntityManager entityManager) {
        entityManager.createNativeQuery("SET LOCAL TRANSACTION ISOLATION LEVEL SERIALIZABLE").executeUpdate();
    }
}
