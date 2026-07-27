package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.CountryBuilder;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.CityDto;
import org.canivora.dto.Country;
import org.canivora.dto.CountryDeliveryResponseDTO;
import org.canivora.dto.StateDto;
import org.canivora.entity.CountryEntity;
import org.canivora.entity.DelieveryStateEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.MasterUncheckedBusinessException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CountryMapper;
import org.canivora.repository.CountryRepository;
import org.canivora.repository.DeliverayStateRepository;
import org.canivora.service.CountryService;
import org.canivora.specification.CountrySpecification;
import org.canivora.utils.CommonUtils;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.SequencePrefix;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import javax.persistence.NonUniqueResultException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class CountryServiceImpl implements CountryService {
    private final CountryRepository countryRepository;
    private final DeliverayStateRepository deliverayStateRepository;

    @Override
    public RequestWrapperDTO<Country, CountryBuilder> addCountry(Country country) {
	    	try {
	        if (CommonUtil.isNullOrEmpty(country) //|| StringUtils.isNotBlank(country.getCountryId())
	                || StringUtils.isBlank(country.getCountryName())) {
	            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
	        }
	        
	        if (countryRepository.existsByNameAndStatus(country.getCountryName(), Boolean.TRUE)) {
	            throw new DuplicateRecordException();
	        }
	        CountryEntity addedCountry = countryRepository.save(CountryMapper.mapToCountryEntity(country));
	        if (CommonUtil.isNullOrEmpty(addedCountry)) {
	            throw new MasterUncheckedBusinessException(String.format(Error.ERROR_CREATE.getDescription(), Domain.COUNTRY.getDescription()),
	                    Error.ERROR_CREATE.getCode());
	        }
	         return CommonRequestWrapperUtil.buildRequestWrapper(country, Domain.COUNTRY.getDescription(),
	                 CountryMapper.mapToCountryBuilder(addedCountry), Domain.COUNTRY.getDescription(),
	                 Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
	    } catch (DuplicateRecordException e) {
	    	e.printStackTrace();
	        throw new DuplicateRecordException();
	    } catch (Exception ex) {
	        if (ex.getCause() instanceof ConstraintViolationException &&
	                StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
	        	ex.printStackTrace();
	            throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.NUMERIC_CODE);
	        }
	        ex.printStackTrace();
	        throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
	    }
    }

    @Override
    public RequestWrapperDTO<List<Country>, List<CountryBuilder>> addCountries(List<Country> countries) {
        try {
            if (CollectionUtils.isNotEmpty(countries) && countries.stream().allMatch(c -> StringUtils.isNoneBlank(c.getCountryName()))) {
                Function<List<Country>, List<CountryEntity>> countryEntity = CountryMapper::mapToCountryEntity;
                List<CountryEntity> countryEntities = countryRepository.saveAll(countryEntity.apply(countries));
                if (CommonUtil.isNullOrEmpty(countryEntities)) {
                    throw new MasterUncheckedBusinessException(
                            String.format(Error.ERROR_CREATE.getDescription(), Domain.COUNTRY.getDescription()),
                            Error.ERROR_CREATE.getCode());
                }
                 return CommonRequestWrapperUtil.buildRequestWrapper(countries, Domain.COUNTRY.getDescription(),
                         countryEntities.stream().map(CountryMapper::mapToCountryBuilder).collect(Collectors.toList()),
                         Domain.COUNTRY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
            } else {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.NUMERIC_CODE);
            }
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, CountryBuilder> getCountryById(String countryId) {
        if (StringUtils.isBlank(countryId) || isCountryIdValid(countryId)) {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
        Optional<CountryEntity> countryEntity = countryRepository.findById(countryId);
        if (countryEntity.isEmpty()) {
           throw new NoRecordsFoundException();
         }
        return CommonRequestWrapperUtil.buildRequestWrapper(countryId, Domain.COUNTRY.getDescription(),
                CountryMapper.mapToCountryBuilder(countryEntity.get()), Domain.COUNTRY.getDescription(),
                Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

      }

    @Override
    public RequestWrapperDTO<Object, List<CountryBuilder>> getFilteredCountries(Country country) {
        Specification<CountryEntity> countrySpecification = CountrySpecification.getFilteredSpecification(country);
        if (CommonUtil.isNullOrEmpty(country)) {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
        List<CountryEntity> countryEntities = countryRepository.findAll(countrySpecification);
        if (CommonUtil.isNullOrEmpty(countryEntities)) {
            throw new NoRecordsFoundException();
        }
        return CommonRequestWrapperUtil.buildRequestWrapper(country, Domain.COUNTRY.getDescription(), countryEntities.stream().
                map(CountryMapper::mapToCountryBuilder).collect(Collectors.toList()), Domain.COUNTRY.getDescription(),
                Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
   }

    @Override
    public RequestWrapperDTO<Object, List<CountryBuilder>> getAllCountries() {
        List<CountryBuilder> countries = countryRepository.findByStatus(Boolean.TRUE, Sort.by(Sort.Direction.ASC, MasterConstants.NAME))
                .stream()
                .map(CountryMapper::mapToCountryBuilder)
                .collect(Collectors.toList());

        if (CommonUtil.isNullOrEmpty(countries)) {
            throw new NoRecordsFoundException();
        }
         return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.COUNTRY.getDescription(), countries,
                 Domain.COUNTRY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
    }

    @Override
    @Transactional
    public RequestWrapperDTO<Country, CountryBuilder> updateCountry(Country country) {
        try {
            if (StringUtils.isBlank(country.getCountryId()) || isCountryIdValid(country.getCountryId())) {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(),
                        Error.ERROR_INVALID_REQ.getCode());
            }
            Optional<CountryEntity> countryEntity = countryRepository.findByCountryIdAndStatus(country.getCountryId(), Boolean.TRUE);
            if (countryEntity.isEmpty()) {
                throw new NoRecordsFoundException();
            }
            if (ObjectUtils.notEqual(countryEntity.get().getName(), country.getCountryName()) &&
                    countryRepository.existsByNameAndStatus(country.getCountryName(), Boolean.TRUE)) {
                throw new DuplicateRecordException();
            }
            deliverayStateRepository.deleteByCountry(countryEntity.get());
            CountryEntity updatedCountry = countryRepository.save(CountryMapper.compareToUpdateCountry(country, countryEntity.get()));
            if (CommonUtil.isNullOrEmpty(updatedCountry)) {
                throw new MasterUncheckedBusinessException(String.format( Error.ERROR_UPDATE.getDescription(),
                        Domain.COUNTRY.getDescription()),
                         Error.ERROR_UPDATE.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(country, Domain.COUNTRY.getDescription(),
                    CountryMapper.mapToCountryBuilder(updatedCountry), Domain.COUNTRY.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));

    } catch (DuplicateRecordException e) {
            throw new DuplicateRecordException();
        } catch (NonUniqueResultException e) {
            throw new MasterUncheckedBusinessException(String.format( Error.ERROR_UPDATE.getDescription(), Domain.COUNTRY.getDescription()),
                     Error.ERROR_UPDATE.getCode());
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.NUMERIC_CODE);
            }
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    @Transactional
    public RequestWrapperDTO<String, Object> deleteCountry(String countryId) {
        if (StringUtils.isBlank(countryId) || isCountryIdValid(countryId)) {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
        Optional<CountryEntity> countryEntity = countryRepository.findByCountryIdAndStatus(countryId, Boolean.TRUE);
        if (countryEntity.isEmpty()) {
            throw new RecordNotFoundException();
        }
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
         countryEntity.get().setStatus(Boolean.FALSE);
        countryEntity.get().setUpdatedAt(createdAt);
        CountryEntity deletedCountry = countryRepository.save(countryEntity.get());
        deliverayStateRepository.deleteByCountry(deletedCountry);
        if (CommonUtil.isNullOrEmpty(deletedCountry)) {
            throw new MasterUncheckedBusinessException(String.format(Error.ERROR_DELETE.getDescription(), Domain.COUNTRY.getDescription()),
                    Error.ERROR_DELETE.getCode());
        }
         return CommonRequestWrapperUtil.buildRequestWrapper(countryId, Domain.COUNTRY.getDescription(), null,
                 Domain.COUNTRY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.DELETE_SUCCESS));
    }

    @Override
    public RequestWrapperDTO<String, List<StateDto>> getStateByCountryId(String countryId) {
        try {
            CountryEntity countryEntity = countryRepository.findById(countryId).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(countryEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
         List<StateDto> stateList=   countryEntity.getStates().stream().map(stateEntity ->{
                StateDto stateDto=new StateDto();
                stateDto.setStateId(stateEntity.getStateId());
                stateDto.setName(stateEntity.getName());
                stateDto.setCode(stateEntity.getCode());
                return stateDto;
            })
                 .sorted(Comparator.comparing(StateDto::getName))
                 .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(stateList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(countryId, Domain.STATE.getDescription(), stateList,
                    Domain.STATE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<CityDto>> getCityByStateId(String stateId) {
        try {
            CountryEntity countryEntity = countryRepository.findByStatesStateId(stateId);
            if (CommonUtil.isNullOrEmpty(countryEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
            List<CityDto> cityDtoList = countryEntity.getStates().stream()
                    .filter(stateEntity -> stateEntity.getStateId().equals(stateId))
                    .flatMap(stateEntity -> stateEntity.getCities().stream())
                    .map(cityEntity -> {
                        CityDto cityDto = new CityDto();
                        cityDto.setCityId(cityEntity.getCityId());
                        cityDto.setName(cityEntity.getName());
                        cityDto.setCode(cityEntity.getCode());
                        return cityDto;
                    })
                    .sorted(Comparator.comparing(CityDto::getName))
                    .collect(Collectors.toList());

            if (CommonUtil.isNullOrEmpty(cityDtoList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(stateId, Domain.CITY.getDescription(), cityDtoList,
                    Domain.CITY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
        }
    }

    private boolean isCountryIdValid(String countryId) {
        return !StringUtils.contains(countryId, SequencePrefix.COU.toString());
    }
    
    @Override
    public RequestWrapperDTO<Object, List<CountryDeliveryResponseDTO>> getCountryIsDelieverable() {
        List<CountryDeliveryResponseDTO> countries = countryRepository.findByIsDelieverableAndStatus(Boolean.TRUE, 
        		Boolean.TRUE, Sort.by(Sort.Direction.ASC, MasterConstants.COUNTRY_ID))
                .stream()
                .map(CountryMapper::mapToCountryDeliveryResponseDTO)
                .collect(Collectors.toList());

        if (CommonUtil.isNullOrEmpty(countries)) {
            throw new NoRecordsFoundException();
        }
         return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.COUNTRY.getDescription(), countries,
                 Domain.COUNTRY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
    }

	@Override
	public RequestWrapperDTO<Country, CountryDeliveryResponseDTO> addDelieverableStates(Country country) {
        try {
            if (CommonUtil.isNullOrEmpty(country) //|| StringUtils.isNotBlank(country.getCountryId())
                    || StringUtils.isBlank(country.getCountryName())) {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
            CountryEntity savedCountryEntity = countryRepository.findByIso2(country.getCountryIsoCode());
            if (CommonUtil.isNullOrEmpty(savedCountryEntity)) {
            	throw new MasterUncheckedBusinessException(String.format(Error.ERROR_CREATE.getDescription(), Domain.COUNTRY.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            List<DelieveryStateEntity> deliverayStateList = deliverayStateRepository.findByCountry(savedCountryEntity);
            if (!CommonUtil.isNullOrEmpty(deliverayStateList)) {
            	throw new DuplicateRecordException();
            }
            savedCountryEntity.setIsDelieverable(country.isDeliverable());
            if (!CommonUtils.isNullOrEmpty(country.getDelieveryState())
            		&& (!CommonUtils.isNullOrEmpty(country.getVendorId()) || !CommonUtils.isNullOrEmpty(country.getVendorName())))
            {
            	for (DelieveryStateEntity states:country.getDelieveryState())
            	{
            		states.setVendorId(country.getVendorId());
            		states.setVendorName(country.getVendorName());
            	}
            	savedCountryEntity.setDelieveryState(country.getDelieveryState());
            }
            CountryEntity addedCountry = countryRepository.save(savedCountryEntity);
            if (CommonUtil.isNullOrEmpty(addedCountry)) {
                throw new MasterUncheckedBusinessException(String.format(Error.ERROR_CREATE.getDescription(), Domain.COUNTRY.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(country, Domain.COUNTRY.getDescription(),
                     CountryMapper.mapToCountryDeliveryResponseDTO(addedCountry), Domain.COUNTRY.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (DuplicateRecordException e) {
        	e.printStackTrace();
            throw new DuplicateRecordException();
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
            	ex.printStackTrace();
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.NUMERIC_CODE);
            }
            ex.printStackTrace();
            throw new MasterUncheckedBusinessException(ex.getMessage(), Error.ERROR_INVALID_REQ.getCode());
        }
    
    }
}
