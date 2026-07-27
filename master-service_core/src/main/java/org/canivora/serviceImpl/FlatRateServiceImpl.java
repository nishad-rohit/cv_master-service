package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.entity.FlatRateEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.FlatRateMapper;
import org.canivora.repository.FlatRateRepository;
import org.canivora.service.FlatRateService;
import org.canivora.specification.FlatRateSpecification;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.FlatRateDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlatRateServiceImpl implements FlatRateService {
    private final FlatRateRepository flatRateRepository;
    @Override
    public RequestWrapperDTO<FlatRateDto, FlatRateDto> addFlatRate(FlatRateDto flatRate) {
        try {
            if (!CommonUtil.isNullOrEmpty(flatRate.getState())){
                List<FlatRateEntity> flatRateEntity =flatRateRepository.findByStateEntityIgnoreCase(flatRate.getState());
                if (!CommonUtil.isNullOrEmpty(flatRateEntity)){
                    throw new DuplicateRecordException(MasterConstants.FLAT_RATE_DUPLICATE_MSG);
                }
            }
            /*if (!CommonUtil.isNullOrEmpty(flatRate.getCity())) {
             List<FlatRateEntity> flatRateEntity = flatRateRepository.findByCityIds(flatRate.getCity());
                if (!CommonUtil.isNullOrEmpty(flatRateEntity)) {
                    throw new DuplicateRecordException(MasterConstants.FLAT_RATE_DUPLICATE_MSG);
                }
            }*/
            FlatRateEntity flatRateEntity= flatRateRepository.save(FlatRateMapper.mapToFlatRate(flatRate));
            if (CommonUtil.isNullOrEmpty(flatRateEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(flatRate, Domain.FLAT_RATE.getDescription(),
                    FlatRateMapper.mapToFlatRate(flatRateEntity), Domain.FLAT_RATE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }catch (DuplicateRecordException ex) {
            throw new DuplicateRecordException(MasterConstants.FLAT_RATE_DUPLICATE_MSG);
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
     }

    @Override
    public RequestWrapperDTO<Object, List<FlatRateDto>> getAllFlatRate(int page, int size) {
        try {
            Page<FlatRateEntity> flatRateEntities = flatRateRepository.findAll(Utils.getPageRequest(page, size, MasterConstants.FLAT_RATE_ID));
            if (CommonUtil.isNullOrEmpty(flatRateEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(flatRateEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.FLAT_RATE.getDescription(),
                    flatRateEntities.stream().map(FlatRateMapper::mapToFlatRate).collect(Collectors.toList()),
                    Domain.FLAT_RATE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);

        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, FlatRateDto> getFlatRateById(String flatRateId) {
        try {
            if (StringUtils.isBlank(flatRateId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            FlatRateEntity flatRateEntity = flatRateRepository.findById(flatRateId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(flatRateEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(flatRateId, Domain.FLAT_RATE.getDescription(),
                    FlatRateMapper.mapToFlatRate(flatRateEntity), Domain.FLAT_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<FlatRateDto, FlatRateDto> updateFlatRate(FlatRateDto flatRateDto) {
        try {
            FlatRateEntity existFlatRateEntity = flatRateRepository.findById(flatRateDto.getFlatId()).orElseThrow(() ->
                    new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription()));

            if (!CommonUtil.isNullOrEmpty(flatRateDto.getState())){
                List<FlatRateEntity> flatRateEntity =flatRateRepository.findByStateEntityIgnoreCase(flatRateDto.getState());
              boolean isExist= flatRateEntity.stream().anyMatch(flatRateEntity1 -> !flatRateEntity1.getFlatId().equals(flatRateDto.getFlatId()));
                if (isExist){
                    throw new DuplicateRecordException(MasterConstants.FLAT_RATE_DUPLICATE_MSG);
                }
            }
           /* if (!CommonUtil.isNullOrEmpty(flatRateDto.getCity())) {
                List<FlatRateEntity> flatRateEntity = flatRateRepository.findByCityIds(flatRateDto.getCity());
                boolean isCityExist= flatRateEntity.stream().anyMatch(flatRateEntity1 ->
                !flatRateEntity1.getFlatId().equals(flatRateDto.getFlatId()));
                if (!CommonUtil.isNullOrEmpty(isCityExist)) {
                    throw new DuplicateRecordException(MasterConstants.FLAT_RATE_DUPLICATE_MSG);
                }
            }*/
            FlatRateEntity flatRateEntity= flatRateRepository.save(FlatRateMapper.compareToFlatRate(flatRateDto, existFlatRateEntity));
            if (CommonUtil.isNullOrEmpty(flatRateEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(flatRateDto, Domain.FLAT_RATE.getDescription(),
                    FlatRateMapper.mapToFlatRate(flatRateEntity), Domain.FLAT_RATE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }catch (DuplicateRecordException ex) {
            throw new DuplicateRecordException(ex.getMessage());
        } catch (Exception ex) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),  Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, String> deleteFlatRate(String flatRateId) {
        try {
            if (StringUtils.isBlank(flatRateId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            FlatRateEntity flatRateEntity = flatRateRepository.findById(flatRateId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(flatRateEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            flatRateRepository.deleteById(flatRateId);
            return CommonRequestWrapperUtil.buildRequestWrapper(flatRateId, Domain.FLAT_RATE.getDescription(),
                    null, Domain.FLAT_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.FLAT_RATE_DELETED_MSG));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, FlatRateDto> getFlatRateByCityName(String cityName) {
        try {
            if (StringUtils.isBlank(cityName) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<FlatRateEntity> flatRateEntity = null;
            if (CommonUtil.isNullOrEmpty(flatRateEntity)) {
            	flatRateEntity = flatRateRepository.findByCityContainingIgnoreCase(cityName);
            	/*if (StringUtils.contains(cityName, SequencePrefix.CIT.toString())){
                    flatRateEntity = flatRateRepository.findByCityContainingIgnoreCase(cityName);
                }
                if (StringUtils.contains(cityName, "STE")){
                    flatRateEntity =flatRateRepository.findByStateEntityIgnoreCase(cityName);
                }*/
                /*if (CommonUtil.isNullOrEmpty(flatRateEntity)){
                  CityEntity cityEntity= cityRepository.findByCityIdAndStatus(cityName, Boolean.TRUE).orElse(null);
                  if (!CommonUtil.isNullOrEmpty(cityEntity) ){
                      assert cityEntity != null;
                      flatRateEntity =flatRateRepository.findByStateEntityIgnoreCase(cityEntity.getStates().getStateId());
                  }
                }*/
            }
            if (CommonUtil.isNullOrEmpty(flatRateEntity)){
                return CommonRequestWrapperUtil.buildRequestWrapper(cityName, Domain.FLAT_RATE.getDescription(),
                        null, Domain.FLAT_RATE.getDescription(), Utils.getStatus(HttpStatus.NOT_FOUND,
                                MasterConstants.FAIL));
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(cityName, Domain.FLAT_RATE.getDescription(),
                    FlatRateMapper.mapToFlatRate(flatRateEntity.get(0)), Domain.FLAT_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } catch (Exception e)
        {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<FlatRateDto, List<FlatRateDto>> sortFlatRates(FlatRateDto flatRateDto, int page, int size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<FlatRateEntity> flatRateEntities = flatRateRepository.findAll(PageRequest.of(page, size, FlatRateMapper.createSort(flatRateDto)));

            if (flatRateEntities.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(flatRateEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(flatRateDto, Domain.FLAT_RATE.getDescription(),
                    flatRateEntities.stream().map(FlatRateMapper::mapToFlatRate).collect(Collectors.toList()), Domain.FLAT_RATE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

	@Override
	public RequestWrapperDTO<FlatRateDto, List<FlatRateDto>> filterShippingMethods(FlatRateDto filterDto, int page, int size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<FlatRateEntity> savedLocaleList = flatRateRepository.findAll(FlatRateSpecification.getAttributeByFilter(filterDto),
                    Utils.getPageRequest(page, size, MasterConstants.CREATED_AT));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<FlatRateDto> categoryDtos = savedLocaleList.stream().map(FlatRateMapper::mapToFlatRate).collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(categoryDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(filterDto, Domain.FLAT_RATE.getDescription(),
                    categoryDtos, Domain.FLAT_RATE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

	@Override
	public RequestWrapperDTO<String, List<FlatRateDto>> searchShippingMethod(String shippingMethodQuery, FlatRateDto flatRateDto, int page,
			int size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            
            Page<FlatRateEntity> savedLocaleList = flatRateRepository.searchFlatRate(shippingMethodQuery,
            		PageRequest.of(page, size, FlatRateMapper.createSort(flatRateDto)));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<FlatRateDto> categoryDtos = savedLocaleList.stream().map(FlatRateMapper::mapToFlatRate).collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(categoryDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(shippingMethodQuery, Domain.FLAT_RATE.getDescription(),
                    categoryDtos, Domain.FLAT_RATE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }


}
