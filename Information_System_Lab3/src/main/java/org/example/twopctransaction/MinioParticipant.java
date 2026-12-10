package org.example.twopctransaction;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.example.exception.TwoPCException;
import org.example.service.MinioService;

import java.util.function.Supplier;
import java.util.logging.Logger;

@Dependent
public class MinioParticipant implements TwoPhaseCommit {

    private static final Logger LOGGER = Logger.getLogger(MinioParticipant.class.getName());

    @Inject
    MinioService minioService;

    private Supplier<Void> minioOperation;
    private String objectKey;
    private ParticipantState state = ParticipantState.INIT;
    private boolean saved = false;

    public void setMinioOperation(String objectKey, byte[] content) {
        this.objectKey = objectKey;
        this.minioOperation = () -> {
            try {
                minioService.save(objectKey, content);
            } catch (Exception e) {
                throw new TwoPCException("Не удалось сохранить файл в MinIO");
            }
            return null;
        };
    }

    @Override
    public boolean prepare() {
        if (minioOperation == null || objectKey == null) {
            state = ParticipantState.ABORT;
            throw new IllegalStateException("Операция MinIO не задана для участника");
        }
        try {
            minioOperation.get();
            saved = true;
            state = ParticipantState.READY;
            return true;
        } catch (RuntimeException e) {
            state = ParticipantState.ABORT;
            saved = false;
            LOGGER.severe("Ошибка во время prepare-операции MinIO: " + e.getMessage());
            if (e.getCause() != null) {
                LOGGER.severe("Первопричина: " + e.getCause().getMessage());
            }
            throw new TwoPCException("Ошибка участника MINIO");
        }
    }

    @Override
    public void commit() {
        if (state != ParticipantState.READY) {
            throw new IllegalStateException("Нельзя выполнить commit: участник не в состоянии READY");
        }
        state = ParticipantState.COMMITTED;
    }

    @Override
    public void rollback() {
        try {
            if (saved && objectKey != null) {
                minioService.deleteFile(objectKey);
            }
        } catch (Exception e) {
            LOGGER.warning("Не удалось удалить файл во время rollback: " + e.getMessage());
        } finally {
            state = ParticipantState.ABORT;
            resetOperation();
        }
    }

    public void cleanup() {
        state = ParticipantState.INIT;
        resetOperation();
    }

    @Override
    public ParticipantState getState() {
        return state;
    }

    private void resetOperation() {
        saved = false;
        minioOperation = null;
        objectKey = null;
    }
}
