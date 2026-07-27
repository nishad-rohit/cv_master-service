package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.CityBuilder;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.CityDto;
import org.canivora.entity.CityEntity;
import org.canivora.entity.StateEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.MasterUncheckedBusinessException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CityMapper;
import org.canivora.predicate.MasterPredicate;
import org.canivora.repository.CityRepository;
import org.canivora.repository.StateRepository;
import org.canivora.service.CityService;
import org.canivora.specification.CitySpecification;
import org.canivora.utils.CommonUtils;
import org.canivora.utils.Utils;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.SequencePrefix;
import org.canivora.exception.*;
import org.canivora.utils.*;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.persistence.NonUniqueResultException;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {
    private final CityRepository cityRepository;
    private final StateRepository repository;

    @Override
    public RequestWrapperDTO<CityDto, CityBuilder> addCity(CityDto city) {
         try {
            if (isCityDTOInvalidToCreate(city)) {
                throw new CustomGlobalException(
                        String.format(Error.ERROR_CREATE.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            Optional<StateEntity> stateRecord = repository.findById(city.getStateId());
            if (stateRecord.isPresent())
            {
            	city.setState(stateRecord.get());
            }
            CityEntity addedCity = cityRepository.save(CityMapper.mapToCityEntity(city));
            if (CommonUtil.isNullOrEmpty(addedCity)) {
                throw new CustomGlobalException(
                        String.format(Error.ERROR_CREATE.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_CREATE.getCode());

            }
             return CommonRequestWrapperUtil.buildRequestWrapper(city, Domain.CITY.getDescription(),
                    CityMapper.mapToCityBuilder(addedCity), Domain.CITY.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.SUCCESS));
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<CityBuilder>> addCities(List<CityDto> cities) {
        try {
            if (CommonUtil.isNullOrEmpty(cities)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                        Error.ERROR_INVALID_REQ.getCode());
            }
            Function<List<CityDto>, List<CityEntity>> entity = CityMapper::mapToCityEntity;
            List<CityEntity> addedCities = cityRepository.saveAll(entity.apply(cities));
            if (CommonUtil.isNullOrEmpty(addedCities)) {
                throw new CustomGlobalException(
                        String.format(Error.ERROR_CREATE.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_CREATE.getCode());

            }
             return CommonRequestWrapperUtil.buildRequestWrapper(cities, Domain.CITY.getDescription(),
                    addedCities.stream().map(CityMapper::mapToCityBuilder).collect(Collectors.toList()), Domain.CITY.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, CityBuilder> getCityById(String cityId) {
        if (CommonUtil.isNullOrEmpty(cityId) || !isCityIdValid(cityId)) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
        CityEntity cityEntity = cityRepository.findByCityIdAndStatus(cityId, Boolean.TRUE)
                .orElseThrow(NoRecordsFoundException::new);
        return CommonRequestWrapperUtil.buildRequestWrapper(cityId, Domain.CITY.getDescription(),
                CityMapper.mapToCityBuilder(cityEntity), Domain.CITY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
     }

    @Override
    public RequestWrapperDTO<Object, List<CityBuilder>> getFilteredCities(CityDto city) {
        Specification<CityEntity> citySpecification = CitySpecification.getFilteredSpecification(city);
        if (CommonUtil.isNullOrEmpty(city)) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                     Error.ERROR_INVALID_REQ.getCode());
        }
        List<CityEntity> cityEntities = cityRepository.findAll(citySpecification);
        if (CommonUtil.isNullOrEmpty(cityEntities)) {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode());
        }
        return CommonRequestWrapperUtil.buildRequestWrapper(city, Domain.CITY.getDescription(),
                cityEntities.stream().filter(MasterPredicate.isCityActive())
                        .map(CityMapper::mapToCityBuilder).collect(Collectors.toList()), Domain.CITY.getDescription(),
                Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
    }

    @Override
    public RequestWrapperDTO<Object, List<CityBuilder>> getAllCities(Integer page, Integer size) {
        Page<CityEntity> cityEntities = cityRepository.findByStatus
                (Boolean.TRUE, CommonUtils.getPageRequest(page, size, MasterConstants.NAME));
        PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(cityEntities);
         return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CITY.getDescription(),
                 cityEntities.stream().map(CityMapper::mapToCityBuilder).collect(Collectors.toList()), Domain.CITY.getDescription(),
                 Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
    }

    @Override
    public RequestWrapperDTO<CityDto, CityBuilder> updateCity(CityDto city) {
        try {
            if (StringUtils.isBlank(city.getCityId()) && !isCityIdValid(city.getCityId())) {
                throw new RecordNotFoundException();
            }
            CityEntity cityEntity = cityRepository.findByCityIdAndStatus(city.getCityId(), Boolean.TRUE)
                    .orElseThrow(() ->
                            new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            CityEntity updatedCity = cityRepository
                    .save(CityMapper.compareToUpdateCity(city, cityEntity));
            if (CommonUtil.isNullOrEmpty(updatedCity)) {
                throw new CustomGlobalException(
                        String.format(Error.ERROR_UPDATE.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_UPDATE.getCode());

            }
             return CommonRequestWrapperUtil.buildRequestWrapper(city, Domain.CITY.getDescription(), CityMapper.mapToCityBuilder(updatedCity),
                     Domain.CITY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (NonUniqueResultException e) {
            throw new CustomGlobalException(
                    String.format(Error.ERROR_UPDATE.getDescription(), Domain.CITY.getDescription()),
                    Error.ERROR_UPDATE.getCode());
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object>  deleteCity(String cityId) {
        {
            if (StringUtils.isBlank(cityId) || !isCityIdValid(cityId)) {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(),
                        Error.ERROR_INVALID_REQ.getCode());
            }
            CityEntity cityEntity =cityRepository.findByCityIdAndStatus(cityId, Boolean.TRUE)
                    .orElseThrow(NoRecordsFoundException::new);
            if (CommonUtil.isNullOrEmpty(cityEntity)) {
                throw new RecordNotFoundException();
            }
            cityEntity.setStatus(Boolean.FALSE);
            CityEntity deletedCity = cityRepository.save(cityEntity);
            if (CommonUtil.isNullOrEmpty(deletedCity)) {
                throw new MasterUncheckedBusinessException(
                        String.format(Error.ERROR_DELETE.getDescription(), Domain.CITY.getDescription()),
                         Error.ERROR_DELETE.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(cityId, Domain.CITY.getDescription(), null,
                    Domain.CITY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.DELETE_SUCCESS));
        }
    }

    @Override
    public RequestWrapperDTO<String, CityBuilder> getCityByName(String name) {
        if (CommonUtil.isNullOrEmpty(name) ) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
        CityEntity cityEntity = cityRepository.findByNameContaining(name)
                .orElseThrow(NoRecordsFoundException::new);
        return CommonRequestWrapperUtil.buildRequestWrapper(name, Domain.CITY.getDescription(),
                CityMapper.mapToCityBuilder(cityEntity), Domain.CITY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
    }

    private boolean isCityDTOInvalidToCreate(CityDto city) {
        return city == null || CommonUtil.isNullOrEmpty(city.getCode()) || CommonUtil.isNullOrEmpty(city.getName());
    }
    private boolean isCityIdValid(String cityId) {
        return StringUtils.contains(cityId, SequencePrefix.CIT.toString());
    }

}
