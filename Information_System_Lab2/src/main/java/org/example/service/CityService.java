package org.example.service;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.example.dto.CityDto;
import org.example.entity.City;
import org.example.exception.ValidationFileException;
import org.example.mapper.CityMapper;
import org.example.repository.CityRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@RequestScoped
public class CityService {
    @Inject
    private CityRepository cityRepository; // бд
    @Inject
    private CityMapper cityMapper;


    public CityDto addCity(CityDto cityDto) {
        City city = cityMapper.toEntity(cityDto);
        cityRepository.save(city);
        return cityDto;
    }

    public List<CityDto> getCitiesPage(int page, int size) {
        List<City> cities = cityRepository.findCityPage(page, size);
        return cities.stream().map(cityMapper::toDto).collect(Collectors.toList());
    }

    public List<CityDto> addCities(List<CityDto> cityDto) {
        List<City> cities = cityDto.stream().map(cityMapper::toEntity).collect(Collectors.toList());
        Set<Integer> ranks = new HashSet<>();
        Set<Integer> passportIds = new HashSet<>();
        for (City city : cities) {
            if (city.getAttractivenessRank() != null) {
                if (ranks.contains(city.getAttractivenessRank())) {
                    throw new ValidationFileException("Такой attractivenessRank уже встречался в файле");
                }
                ranks.add(city.getAttractivenessRank());
            }
            if (city.getGovernor() != null) {
                if (city.getGovernor().getPassportId() != null) {
                    if (passportIds.contains(city.getGovernor().getPassportId())) {
                        throw new ValidationFileException("Такой passportID уже встречался в файле");
                    }
                    passportIds.add(city.getGovernor().getPassportId());
                }
            }
        }
        List<City> savedCities = cityRepository.saveAll(cities);
        return savedCities.stream().map(cityMapper::toDto).collect(Collectors.toList());
    }

    public CityDto modifyCity(CityDto dto) {
        City city = cityMapper.toEntity(dto);
        City updated = cityRepository.update(city);
        return cityMapper.toDto(updated);
    }

    public long countCities() {
        return cityRepository.countCites();
    }


    public City removeCity(Integer id) {
        return cityRepository.delete(id);
    }

    public List<CityDto> loadCitiesWithTimezoneFunc(int timezone) {
        List<City> cities = cityRepository.findCitiesWithTimezoneFunc(timezone);
        return cities.stream().map(cityMapper::toDto).collect(Collectors.toList());
    }

    public List<CityDto> loadCityWithMinPopulation() {
        List<City> cities = cityRepository.findCityWithMinPopulation();
        return cities.stream().map(cityMapper::toDto).collect(Collectors.toList());
    }

    public int loadCountMetersAboveSeaLevelCount(int selectNumber) {
        return cityRepository.countMetersAboveSeaLevel(selectNumber);
    }

    public double loadDistanceToMaxAreaCity() {
        return cityRepository.findDistanceToMaxAreaCity();
    }

}
