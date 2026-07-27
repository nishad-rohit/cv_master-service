package org.canivora.mapper;

import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.CityBuilder;
import org.canivora.dto.CityDto;
import org.canivora.entity.CityEntity;
import org.canivora.entity.CountryEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;
@Component
@NoArgsConstructor
public class CityMapper {


    public static CityBuilder mapToCityBuilder(CityEntity entity) {
        return CityBuilder.builder()
                .cityId(entity.getCityId())
                .name(entity.getName())
                .state(entity.getStates().getName())
                .country(entity.getStates().getCountry().getName())
                .countryId(entity.getStates().getCountry().getCountryId())
/*                .country(entity.getCountry().getName()).code(entity.getCode())
                .countryId(entity.getCountry().getCountryId()).countryCode(entity.getCountry().getIso3())
                .countryCode(entity.getCountry().getNumericCode())*/
                .active(entity.getStatus()).build();
    }

    public static CityEntity mapToCityEntity(CityDto dto) {
        CityEntity entity = new CityEntity();
        entity.setCityId(dto.getCityId());
        if (StringUtils.isNotBlank(dto.getCode())) {
            entity.setCode(dto.getCode());
        }
        if (StringUtils.isNotBlank(dto.getCountryId())) {
            CountryEntity countryEntity = new CountryEntity();
            countryEntity.setCountryId(dto.getCountryId());
            countryEntity.setName(dto.getCountryName());
            countryEntity.setNumericCode(dto.getCountryCode());
     //       entity.setCountry(countryEntity);
        }
        if (StringUtils.isNotBlank(dto.getName())) {
            entity.setName(dto.getName());
        }
        entity.setStates(dto.getState()!=null?dto.getState():null);
        entity.setStatus(dto.isActive());
        return entity;
    }

    public static List<CityEntity> mapToCityEntity(List<CityDto> dtos) {
        return dtos.stream().map(CityMapper::mapToCityEntity).collect(Collectors.toList());
    }

    public static CityEntity compareToUpdateCity(CityDto city, CityEntity cityEntity) {
        if (StringUtils.isNotBlank(city.getCode()) && !city.getCode().equals(cityEntity.getCode())) {
            cityEntity.setCode(city.getCode());
        }

        if (StringUtils.isNotBlank(city.getName()) && !city.getName().equals(cityEntity.getName())) {
            cityEntity.setName(city.getName());
        }

        if (StringUtils.isNotBlank(city.getCountryId())
              //  && !city.getCountryId().equals(cityEntity.getCountry().getCountryId())
        ) {
            CountryEntity countryEntity = new CountryEntity();
            countryEntity.setCountryId(city.getCountryId());
        }
        return cityEntity;
    }
}