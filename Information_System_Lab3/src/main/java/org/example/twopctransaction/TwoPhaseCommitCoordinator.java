package org.example.twopctransaction;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@ApplicationScoped
public class TwoPhaseCommitCoordinator {
    private static final Logger LOGGER = Logger.getLogger(TwoPhaseCommitCoordinator.class.getName());

    public void execute(List<TwoPhaseCommit> participants) throws Exception {
        if (participants == null || participants.isEmpty()) {
            return;
        }

        List<TwoPhaseCommit> preparedParticipants = new ArrayList<>();

        LOGGER.info("Запуск двухфазного коммита: фаза prepare");
        for (TwoPhaseCommit participant : participants) {
            try {
                if (participant.prepare()) {
                    preparedParticipants.add(participant);
                    LOGGER.info("Участник успешно подготовлен: " + participant.getClass().getSimpleName() + ", состояние=" + participant.getState());
                } else {
                    LOGGER.severe("Участник вернул prepare=false: " + participant.getClass().getSimpleName());
                    rollbackParticipants(preparedParticipants);
                    throw new Exception("Двухфазный коммит не выполнен: участник вернул prepare=false");
                }
            } catch (Exception e) {
                LOGGER.severe("Ошибка во время prepare-фазы для " + participant.getClass().getSimpleName() + ": " + e.getMessage());
                rollbackParticipants(preparedParticipants);
                throw new Exception("Ошибка на prepare-фазе", e);
            }
        }

        LOGGER.info("Все участники подготовлены. Запуск commit-фазы");
        try {
            for (TwoPhaseCommit participant : preparedParticipants) {
                try {
                    participant.commit();
                    LOGGER.info("Участник успешно закоммичен: " + participant.getClass().getSimpleName() + ", состояние=" + participant.getState());
                } catch (Exception e) {
                    LOGGER.severe("Ошибка во время commit-фазы для " + participant.getClass().getSimpleName() + ": " + e.getMessage());
                    rollbackParticipants(preparedParticipants);
                    throw new Exception("Ошибка на commit-фазе", e);
                }
            }
            LOGGER.info("Двухфазный коммит успешно завершен");
            cleanupParticipants(preparedParticipants);
        } catch (Exception e) {
            LOGGER.severe("Ошибка во время commit-фазы: " + e.getMessage());
            rollbackParticipants(preparedParticipants);
            throw e;
        }
    }

    private void cleanupParticipants(List<TwoPhaseCommit> participants) {
        for (TwoPhaseCommit participant : participants) {
            if (participant instanceof MinioParticipant) {
                ((MinioParticipant) participant).cleanup();
            }
            if (participant instanceof DatabaseParticipant) {
                ((DatabaseParticipant) participant).cleanup();
            }
        }
    }

    private void rollbackParticipants(List<TwoPhaseCommit> participants) {
        for (TwoPhaseCommit participant : participants) {
            try {
                participant.rollback();
                LOGGER.info("Участник откатан: " + participant.getClass().getSimpleName() + ", состояние=" + participant.getState());
            } catch (Exception e) {
                LOGGER.severe("Ошибка во время rollback для " + participant.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }
}
