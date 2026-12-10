package org.example.service;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.example.dto.HumanDto;
import org.example.entity.Human;
import org.example.mapper.HumanMapper;
import org.example.repository.HumanRepository;

import java.util.List;
import java.util.stream.Collectors;

@RequestScoped
public class HumanService {
    @Inject
    HumanMapper humanMapper;
    @Inject
    HumanRepository humanRepository;

    public HumanDto addHuman(HumanDto humanDto) {
        Human human = humanMapper.toEntity(humanDto);
        humanRepository.save(human);
        return humanDto;
    }

    public List<HumanDto> loadAllHumans() {
        List<Human> humans = humanRepository.findAll();
        return humans.stream().map(humanMapper::toDto).collect(Collectors.toList());
    }

    public HumanDto updateHuman(Integer id, HumanDto humanDto) {
        Human human = humanMapper.toEntity(humanDto);
        Human updatedHuman = humanRepository.update(id, human);
        return humanMapper.toDto(updatedHuman);
    }

    public void deleteHuman(Integer id) {
        humanRepository.delete(id);
    }

    public List<HumanDto> getHumansPage(int page, int size) {
        List<Human> humans = humanRepository.findHumanPage(page, size);
        return humans.stream().map(humanMapper::toDto).collect(Collectors.toList());
    }

    public long countHumans() {
        return humanRepository.countHumans();
    }


}
