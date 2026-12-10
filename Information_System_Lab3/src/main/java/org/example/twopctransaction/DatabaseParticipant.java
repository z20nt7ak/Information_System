package org.example.twopctransaction;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.function.Supplier;

@Dependent
public class DatabaseParticipant implements TwoPhaseCommit {

    @Inject
    EntityManager entityManager;

    private Supplier<Void> databaseOperation;
    private EntityTransaction transaction;
    private ParticipantState state = ParticipantState.INIT;

    public void setOperation(Supplier<Void> operation) {
        this.databaseOperation = operation;
    }

    @Override
    public boolean prepare() {
        if (databaseOperation == null) {
            state = ParticipantState.ABORT;
            throw new IllegalStateException("Операция БД не задана для участника");
        }
        try {
            transaction = entityManager.getTransaction();
            transaction.begin();
            databaseOperation.get();
            entityManager.flush();
            state = ParticipantState.READY;
            return true;
        } catch (RuntimeException e) {
            rollback();
            throw e;
        }
    }

    @Override
    public void commit() throws Exception {
        if (state != ParticipantState.READY) {
            throw new IllegalStateException("Нельзя выполнить commit: участник не в состоянии READY");
        }
        try {
            if (transaction != null && transaction.isActive()) {
                transaction.commit();
            }
            state = ParticipantState.COMMITTED;
        } catch (RuntimeException e) {
            state = ParticipantState.ABORT;
            throw new Exception("Не удалось зафиксировать транзакцию БД", e);
        }
    }

    @Override
    public void rollback() {
        try {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
        } finally {
            state = ParticipantState.ABORT;
        }
    }

    public void cleanup() {
        state = ParticipantState.INIT;
        databaseOperation = null;
        transaction = null;
    }

    @Override
    public ParticipantState getState() {
        return state;
    }
}
