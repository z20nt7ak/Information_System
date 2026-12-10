package org.example.utility;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import lombok.Getter;
import org.apache.commons.dbcp2.BasicDataSource;
import java.sql.Connection;
import java.time.Duration;
import java.util.logging.Logger;

@WebListener
public class DataBaseInitializer implements ServletContextListener {
    private static final Logger logger = Logger.getLogger(DataBaseInitializer.class.getName());
    private static BasicDataSource dataSource;
    private static final Object LOCK = new Object();
    @Getter
    private static volatile boolean poolBlocked = false;

    @Override
    public void contextInitialized(ServletContextEvent servletContextEvent) {
        try {
            initDataSource();
            logger.info("Инициализация завершена успешно!");
        } catch (Exception e) {
            logger.severe("Операции с БД недоступны!");
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Остановка приложения, закрытие соединений...");
        safeClose();
    }

    private static void initDataSource() {
        logger.info("Инициализация пула соединений Apache Commons DBCP2");
        try {
            String user = System.getenv("db_user");
            String password = System.getenv("db_password");
            dataSource = new BasicDataSource();
            dataSource.setDriverClassName("org.postgresql.Driver");
            dataSource.setUrl("jdbc:postgresql://localhost:5432/studs");
            dataSource.setUsername(user);
            dataSource.setPassword(password);
            dataSource.setInitialSize(2);
            dataSource.setMinIdle(2);
            dataSource.setMaxTotal(10);
            dataSource.setDurationBetweenEvictionRuns(Duration.ofMinutes(1));
            dataSource.setSoftMinEvictableIdle(Duration.ofMinutes(10));
            dataSource.setMaxWait(Duration.ofSeconds(30));
            dataSource.setValidationQuery("SELECT 1");
            dataSource.setTestOnBorrow(true);
            dataSource.setTestWhileIdle(true);
            dataSource.setTestOnReturn(false);
            dataSource.setPoolPreparedStatements(false);

            try (Connection c = dataSource.getConnection()) {
                logger.info("DBCP2 OK: " + (c != null));
            }
        } catch (Exception e) {
            logger.severe("Ошибка при инициализации DBCP2: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public static BasicDataSource getDataSource() {
        synchronized (LOCK) {
            if (poolBlocked) {
                throw new IllegalStateException("Пул БД заблокирован");
            }
            if (dataSource == null) {
                initDataSource();
            }
            return dataSource;
        }
    }

    public static void closeAndBlockPool() {
        synchronized (LOCK) {
            poolBlocked = true;
            if (dataSource != null) {
                try {
                    dataSource.close();
                } catch (Exception ignored) {
                } finally {
                    dataSource = null;
                }
            }
            logger.info("Пул БД закрыт и заблокирован");
        }
    }

    public static void openPool() {
        synchronized (LOCK) {
            poolBlocked = false;
            if (dataSource == null) {
                initDataSource();
            }
            logger.info("Пул БД разблокирован");
        }
    }


    public void safeClose() {
        try {
            if (dataSource != null) {
                dataSource.close();
                dataSource = null;
            }
        } catch (Exception ignored) {}
    }
}
