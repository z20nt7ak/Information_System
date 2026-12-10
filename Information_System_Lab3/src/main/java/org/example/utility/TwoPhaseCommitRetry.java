package org.example.utility;

import org.example.exception.TwoPCException;

import java.sql.SQLException;
import java.util.function.Supplier;

public final class TwoPhaseCommitRetry {
    private TwoPhaseCommitRetry() {
    }

    public static <T> T execute(Supplier<T> operation) {
        int maxAttempts = 5;
        long delay = 20;
        double multiplier = 1.5;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return operation.get();
            } catch (RuntimeException e) {
                if (!isRetryable(e) || attempt == maxAttempts) {
                    break;
                }
                sleep(delay);
                delay = (long) Math.ceil(delay * multiplier);
            }
        }

        throw new TwoPCException("Ошибка во время выполнения двухфазного коммита");
    }

    private static boolean isRetryable(Throwable throwable) {
        SQLException sqlException = findSqlException(throwable);
        return sqlException != null && "40001".equals(sqlException.getSQLState());
    }

    private static SQLException findSqlException(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof SQLException) {
                return (SQLException) current;
            }
            current = current.getCause();
        }
        return null;
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Ретрай прерван", interruptedException);
        }
    }
}
