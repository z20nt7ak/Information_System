package org.example.utility;

import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.exception.PsqlParserException;

import java.sql.SQLException;
import java.util.function.Supplier;

@RequestScoped
public final class Retry {

    public static <T> T RetryTransaction(EntityManager entityManager, Supplier<T> function) {
        int maxAttempts = 10;
        long delay = 10;
        double multiplier = 1.5;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            EntityTransaction transaction = entityManager.getTransaction();
            try {
                transaction.begin();
                T result = function.get();
                transaction.commit();
                return result;
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                if (!isRetryable(exception) || attempt == maxAttempts) {
                    throw new PsqlParserException(exception);
                }
                sleep(delay);
                delay = (long) Math.ceil(delay * multiplier);
            }
        } throw new RuntimeException("Возникла ошибка при попытке Retry");
    }

    private static boolean isRetryable(RuntimeException e) {
        SQLException sqlException = findSqlException(e);
        if (sqlException != null) {
            String state = sqlException.getSQLState();
            if ("40001".equals(state)) {
                return true;
            }
        }
        return false;
    }

    private static SQLException findSqlException(Throwable exception) {
        Throwable currentException = exception;
        while (currentException != null) {
            if (currentException instanceof SQLException) {
                return (SQLException) currentException;
            }
            currentException = currentException.getCause();
        }
        return null;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Retry interrupted", interruptedException);
        }
    }
}