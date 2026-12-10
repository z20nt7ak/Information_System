package org.example.cashe;

import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManagerFactory;
import org.example.utility.DataSource;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import java.util.logging.Logger;

@Interceptor
@CasheLog
public class CasheStatistics {
    private static final Logger LOGGER = Logger.getLogger(CasheStatistics.class.getName());
    private static final String SEPARATOR = "==============================================";

    @Inject
    private CasheManager cacheManager;

    @Inject
    private DataSource dataSource;

    @AroundInvoke
    public Object logCacheStatistics(InvocationContext context) throws Exception {
        if (!cacheManager.isStatisticsLoggingEnabled()) {
            return context.proceed();
        }

        long beforeL2Hits = 0;
        long beforeL2Misses = 0;

        try {
            EntityManagerFactory realEmf = dataSource.getEntityManagerFactory();
            SessionFactory sessionFactory = realEmf.unwrap(SessionFactory.class);
            Statistics stats = sessionFactory.getStatistics();
            beforeL2Hits = stats.getSecondLevelCacheHitCount();
            beforeL2Misses = stats.getSecondLevelCacheMissCount();
        } catch (Exception e) {
            LOGGER.warning("Ошибка инициализации кэша: " + e.getMessage());
        }

        try {
            Object result = context.proceed();
            return result;
        } finally {
            logCacheStats(context.getMethod().getName(), beforeL2Hits, beforeL2Misses);
        }
    }

    private void logCacheStats(String methodName, long beforeL2Hits, long beforeL2Misses) {
        try {
            EntityManagerFactory realEmf = dataSource.getEntityManagerFactory();
            SessionFactory sessionFactory = realEmf.unwrap(SessionFactory.class);
            Statistics stats = sessionFactory.getStatistics();
            long l2Hits = stats.getSecondLevelCacheHitCount() - beforeL2Hits;
            long l2Misses = stats.getSecondLevelCacheMissCount() - beforeL2Misses;

            LOGGER.info(SEPARATOR);
            LOGGER.info("=== L2 Cache статистика для метода: " + methodName + " ===");
            LOGGER.info("Cache Hits: " + l2Hits);
            LOGGER.info("Cache Misses: " + l2Misses);
            LOGGER.info(SEPARATOR);
        } catch (Exception e) {
            LOGGER.warning("Ошибка получения статистики L2 кэша : " + e.getMessage());
        }
    }
}