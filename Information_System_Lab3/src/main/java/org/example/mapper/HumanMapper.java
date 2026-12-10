package org.example.mapper;
import jakarta.enterprise.context.ApplicationScoped;
import org.example.dto.HumanDto;
import org.example.entity.Human;

@ApplicationScoped
public class HumanMapper {

    public Human toEntity(HumanDto humanDto) {
        Human human = new Human();
        human.setId(humanDto.getId());
        human.setPassportId(humanDto.getPassportId());
        human.setHeight(humanDto.getHeight());
        return human;
    }

    public HumanDto toDto(Human human) {
        HumanDto humanDto = new HumanDto();
        humanDto.setId(human.getId());
        humanDto.setPassportId(human.getPassportId());
        humanDto.setHeight(human.getHeight());
        return humanDto;
    }
}
