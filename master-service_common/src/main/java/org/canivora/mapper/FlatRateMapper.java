package org.canivora.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.canivora.dto.FlatRateDto;
import org.canivora.entity.FlatRateEntity;
import org.canivora.enums.FlatRateType;
import org.canivora.enums.Status;
import org.canivora.utils.CommonUtil;

import java.math.BigDecimal;
import java.util.*;
@Component
@RequiredArgsConstructor
public class FlatRateMapper {


    public static FlatRateEntity mapToFlatRate(FlatRateDto flatRateDto){
        FlatRateEntity flatRateEntity=new FlatRateEntity();
        flatRateEntity.setLocale(flatRateDto.getLocale());
        flatRateEntity.setChannel(flatRateDto.getChannel());
        flatRateEntity.setRate(flatRateDto.getRate());
        flatRateEntity.setFlatType(flatRateDto.getFlatType());
        flatRateEntity.setTitle(flatRateDto.getTitle());
        flatRateEntity.setDescription(flatRateDto.getDescription());
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getStatus())){
            flatRateEntity.setStatus(flatRateDto.getStatus());
        }else {
            flatRateEntity.setStatus(Status.ACTIVE);
        }
         if (!CommonUtil.isNullOrEmpty(flatRateDto.getCity())) {
             flatRateEntity.setCity(flatRateDto.getCity());
        }
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getState())){
           // StateEntity stateEntity=  stateRepository.findById(flatRateDto.getStateId()).orElse(null);
                flatRateEntity.setStateEntity(flatRateDto.getState());
        }
        flatRateEntity.setCountry(flatRateDto.getCountry());
        return flatRateEntity;
    }

    public static FlatRateDto mapToFlatRate(FlatRateEntity flatRateEntity){
        FlatRateDto flatRateDto=new FlatRateDto();
        flatRateDto.setFlatId(flatRateEntity.getFlatId());
        flatRateDto.setFlatType(flatRateEntity.getFlatType());
        flatRateDto.setLocale(flatRateEntity.getLocale());
        flatRateDto.setChannel(flatRateEntity.getChannel());
        flatRateDto.setRate(flatRateEntity.getRate());
        flatRateDto.setTitle(flatRateEntity.getTitle());
        flatRateDto.setDescription(flatRateEntity.getDescription());
        flatRateDto.setStatus(flatRateEntity.getStatus());
        flatRateDto.setCountry(flatRateEntity.getCountry());
        flatRateDto.setState(flatRateEntity.getStateEntity());
        flatRateDto.setCity(flatRateEntity.getCity());
       /* if (!CommonUtil.isNullOrEmpty(flatRateEntity.getStateEntity()) && CommonUtil.isNullOrEmpty(flatRateEntity.getCity())){
            CountryEntity countryEntity = flatRateEntity.getStateEntity().getCountry();
            flatRateDto.setCountry(countryEntity.getName());
            flatRateDto.setCountryId(countryEntity.getCountryId());

            CityDto cityDto = new CityDto();
            List<CityDto> cityDtoList = new ArrayList<>();
            if (CommonUtil.isNullOrEmpty(flatRateEntity.getCity())){
                cityDto.setName("All Cities");
                cityDtoList.add(cityDto);
            }
            flatRateDto.setStates(Collections.singletonList(mapToState(flatRateEntity.getStateEntity(), cityDtoList)));
        }
        if (!CommonUtil.isNullOrEmpty(flatRateEntity.getCity()) && CommonUtil.isNullOrEmpty(flatRateEntity.getStateEntity())) {
            CityEntity cityEntity = flatRateEntity.getCity().iterator().next();
            StateEntity stateEntity = cityEntity.getStates();
            CountryEntity countryEntity = stateEntity.getCountry();
            flatRateDto.setCountry(countryEntity.getName());
            flatRateDto.setCountryId(countryEntity.getCountryId());
            List<CityDto> cityDtoList = flatRateEntity.getCity().stream()
                    .map(city -> {
                        CityDto cityDto = new CityDto();
                        cityDto.setCityId(city.getCityId());
                        cityDto.setCode(city.getCode());
                        cityDto.setName(city.getName());
                        return cityDto;
                    })
                    .collect(Collectors.toList());

            flatRateDto.setStates(Collections.singletonList(mapToState(stateEntity, cityDtoList)));
        }*/

        return flatRateDto;
    }

    /*private static StateDto mapToState(StateEntity stateEntity, List<CityDto> dtoList){
        StateDto stateDto=new StateDto();
        stateDto.setStateId(stateEntity.getStateId());
        stateDto.setName(stateEntity.getName());
        stateDto.setCode(stateEntity.getCode());
        if (!CommonUtil.isNullOrEmpty(dtoList)){
            stateDto.setCities(dtoList);
        }
        return stateDto;
    }*/

    public static FlatRateEntity compareToFlatRate(FlatRateDto flatRateDto, FlatRateEntity flatRateEntity) {
        flatRateEntity.setRate(flatRateDto.getRate());
        flatRateEntity.setFlatType(flatRateDto.getFlatType());
        flatRateEntity.setTitle(flatRateDto.getTitle());
        flatRateEntity.setDescription(flatRateDto.getDescription());
        flatRateEntity.setStatus(flatRateDto.getStatus());
        flatRateEntity.setCity(flatRateDto.getCity());
        flatRateEntity.setStateEntity(flatRateDto.getState());
        flatRateEntity.setCountry(flatRateDto.getCountry());
        /*if (!CommonUtil.isNullOrEmpty(flatRateDto.getStateId()) && StringUtils.contains(flatRateDto.getStateId(), "STE")){
            if (flatRateEntity.getCity() != null) {
                flatRateEntity.getCity().clear();
            }
            StateEntity stateEntity=  stateRepository.findById(flatRateDto.getStateId()).orElse(null);
            if (!CommonUtil.isNullOrEmpty(stateEntity)){
                flatRateEntity.setStateEntity(stateEntity);
            }
        }else {
            flatRateEntity.setStateEntity(null);
        }
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getCity())) {
            Set<CityEntity> cities = flatRateDto.getCity().stream()
                    .map(cityId -> cityRepository.findById(cityId).orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            flatRateEntity.setCity(cities);
        }*/
        return flatRateEntity;
    }

    public static Sort createSort(FlatRateDto flatRateDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getFlatId())) {
            if (flatRateDto.getFlatId().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (flatRateDto.getFlatId().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getStates())){
            if (flatRateDto.getStatus().equals(Status.ACTIVE)) {
                orders.add(Sort.Order.asc("status"));
            }
            if (flatRateDto.getStatus().equals(Status.INACTIVE)) {
                orders.add(Sort.Order.desc("status"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getFlatType())){
            if (flatRateDto.getFlatType().equals(FlatRateType.UNIT)) {
                orders.add(Sort.Order.asc("flatType"));
            }
            if (flatRateDto.getFlatType().equals(FlatRateType.ORDER)) {
                orders.add(Sort.Order.desc("flatType"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getRate())){
            int rateCompare = flatRateDto.getRate().compareTo(BigDecimal.ZERO);
            if (rateCompare == 0) {
                orders.add(Sort.Order.asc("rate"));
            } else if (rateCompare == 1) {
                orders.add(Sort.Order.desc("rate"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getTitle())) {
            if (flatRateDto.getTitle().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("title").ignoreCase());
            }
            if (flatRateDto.getTitle().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("title").ignoreCase());
            }
        }
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getStateId())) {
            if (flatRateDto.getStateId().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("stateEntity").ignoreCase());
            }
            if (flatRateDto.getStateId().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("stateEntity").ignoreCase());
            }
        }
        if (!CommonUtil.isNullOrEmpty(flatRateDto.getCountry())) {
            if (flatRateDto.getCountry().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("country").ignoreCase());
            }
            if (flatRateDto.getCountry().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("country").ignoreCase());
            }
        }
         return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
