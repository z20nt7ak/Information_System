package org.example.cashe;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CasheManager {
    private volatile boolean statisticsLoggingEnabled = true;

    public boolean isStatisticsLoggingEnabled() {
        return statisticsLoggingEnabled;
    }

    public void enableStatisticsLogging() {
        statisticsLoggingEnabled = true;
    }

    public void disableStatisticsLogging() {
        statisticsLoggingEnabled = false;
    }
}
