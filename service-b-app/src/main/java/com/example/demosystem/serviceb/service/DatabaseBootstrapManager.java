package com.example.demosystem.serviceb.service;

import io.quarkus.scheduler.Scheduled;
import io.quarkus.scheduler.Scheduled.ConcurrentExecution;
import jakarta.enterprise.context.ApplicationScoped;
import org.flywaydb.core.Flyway;
import org.jboss.logging.Logger;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.ReentrantLock;

@ApplicationScoped
public class DatabaseBootstrapManager {

    private static final Logger LOG = Logger.getLogger(DatabaseBootstrapManager.class);
    private static final String TEMPORARY_OUTAGE_MESSAGE = "Order service database is temporarily unavailable";

    private final Flyway flyway;
    private final AtomicBoolean ready = new AtomicBoolean(false);
    private final ReentrantLock migrationLock = new ReentrantLock();

    public DatabaseBootstrapManager(Flyway flyway) {
        this.flyway = flyway;
    }

    public void ensureReady() {
        if (ready.get() || attemptMigration()) {
            return;
        }
        throw new BackendUnavailableException(TEMPORARY_OUTAGE_MESSAGE);
    }

    public void markUnavailable() {
        ready.set(false);
    }

    public boolean isReady() {
        return ready.get();
    }

    @Scheduled(every = "{demo.db.bootstrap.retry-interval}", concurrentExecution = ConcurrentExecution.SKIP)
    void retryMigration() {
        if (!ready.get()) {
            attemptMigration();
        }
    }

    private boolean attemptMigration() {
        migrationLock.lock();

        try {
            if (ready.get()) {
                return true;
            }
            flyway.migrate();
            ready.set(true);
            LOG.info("Database migrations completed successfully");
            return true;
        } catch (Exception exception) {
            ready.set(false);
            LOG.warn("Database is not ready yet; service will continue running", exception);
            return false;
        } finally {
            migrationLock.unlock();
        }
    }
}
