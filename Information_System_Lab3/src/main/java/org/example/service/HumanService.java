package org.example.service;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import org.example.dto.HumanDto;
import org.example.entity.Human;
import org.example.mapper.HumanMapper;
import org.example.repository.HumanRepository;
import org.example.utility.Retry;
import org.example.utility.TransactionSetSerializableIsolation;

import java.util.List;
import java.util.stream.Collectors;


@RequestScoped
public class HumanService {
    @Inject
    HumanMapper humanMapper;
    @Inject
    HumanRepository humanRepository;
    @Inject
    EntityManager entityManager;
    @Inject
    TransactionSetSerializableIsolation transactionIsolationLevel;

    public HumanDto addHuman(HumanDto humanDto) {
        return Retry.RetryTransaction(entityManager, () -> {
            transactionIsolationLevel.setSerializableIsolation(entityManager);
            Human human = humanMapper.toEntity(humanDto);
            humanRepository.save(human);
            return humanMapper.toDto(human);
        });
    }

    public HumanDto updateHuman(HumanDto humanDto) {
        return Retry.RetryTransaction(entityManager, () -> {
            transactionIsolationLevel.setSerializableIsolation(entityManager);
            Human human = humanMapper.toEntity(humanDto);
            Human updatedHuman = humanRepository.update(human);
            return humanMapper.toDto(updatedHuman);
        });
    }

    public Integer deleteHuman(Integer id) {
        return Retry.RetryTransaction(entityManager, () -> {
            transactionIsolationLevel.setSerializableIsolation(entityManager);
            humanRepository.delete(id);
            return id;
        });
    }


    public List<HumanDto> loadAllHumans() {
        List<Human> humans = humanRepository.findAll();
        return humans.stream().map(humanMapper::toDto).collect(Collectors.toList());
    }

    public List<HumanDto> getHumansPage(int page, int size) {
        List<Human> humans = humanRepository.findHumanPage(page, size);
        return humans.stream().map(humanMapper::toDto).collect(Collectors.toList());
    }

    public long countHumans() {
        return humanRepository.countHumans();
    }
}
