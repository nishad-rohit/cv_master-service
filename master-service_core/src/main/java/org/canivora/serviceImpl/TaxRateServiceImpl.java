package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.entity.TaxCategoriesEntity;
import org.canivora.entity.TaxRateEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.TaxRateMapper;
import org.canivora.repository.TaxCategoriesRepository;
import org.canivora.repository.TaxRateRepository;
import org.canivora.service.TaxRateService;
import org.canivora.specification.TaxRateSpecification;
import org.canivora.utils.Utils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.TaxRateDto;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaxRateServiceImpl implements TaxRateService {
    private final TaxRateRepository taxRateRepository;
    private final TaxCategoriesRepository taxCategoriesRepository;

    @Override
    public RequestWrapperDTO<TaxRateDto, TaxRateDto> addTaxRate(TaxRateDto taxRateDto) {
        try {
            if (isTaxRateDtoInvalidToCreate(taxRateDto)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            List<TaxRateEntity> taxCategories = taxRateRepository.findAllByIdentifierIgnoreCase(taxRateDto.getIdentifier().toLowerCase());
            if (!CommonUtil.isNullOrEmpty(taxCategories)) {
                throw new DuplicateRecordException(MasterConstants.DUPLICATE_TAX_RATE_SUCCESS_MSG);
            }

            TaxRateEntity savedTaxCategories = taxRateRepository.save(TaxRateMapper.mapToTaxRateEntity(taxRateDto));
            if (CommonUtil.isNullOrEmpty(savedTaxCategories)) {
                throw new CustomGlobalException(Error.ERROR_CREATE.getCode(), String.format(Error.ERROR_CREATE.getDescription(), ""));
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(taxRateDto, Domain.TAX_RATE.getDescription(),
                    TaxRateMapper.mapToTaxRateDto(savedTaxCategories), Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.ADDED_TAX_RATE_SUCCESS_MSG));
        } catch (DuplicateRecordException e) {
            throw new DuplicateRecordException(MasterConstants.DUPLICATE_TAX_RATE_SUCCESS_MSG);
        }
    }

    private boolean isTaxRateDtoInvalidToCreate(TaxRateDto taxRateDto) {
        return taxRateDto == null || CommonUtil.isNullOrEmpty(taxRateDto.getIdentifier()) ||
                CommonUtil.isNullOrEmpty(taxRateDto.getTaxRate());
    }

    //                CommonUtil.isNullOrEmpty(taxRateDto.getCountry()) || CommonUtil.isNullOrEmpty(taxRateDto.getState()) ||
    @Override
    public RequestWrapperDTO<String, TaxRateDto> getTaxRateById(String taxRateById) {
        try {
            Optional<TaxRateEntity> savedTaxRateList = taxRateRepository.findById(taxRateById);
            if (savedTaxRateList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(taxRateById, Domain.TAX_RATE.getDescription(),
                    TaxRateMapper.mapToTaxRateDto(savedTaxRateList.get()), Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<TaxRateDto, TaxRateDto> updateTaxRate(TaxRateDto taxRateDto) {
        try {
            Optional<TaxRateEntity> existTaxRateList = taxRateRepository.findById(taxRateDto.getTaxRateId());
            if (existTaxRateList.isEmpty()) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            TaxRateEntity savedTaxRate = taxRateRepository.save(TaxRateMapper.mapToUpdateTaxRate(existTaxRateList.get(), taxRateDto));
            if (CommonUtil.isNullOrEmpty(savedTaxRate)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(taxRateDto, Domain.TAX_RATE.getDescription(),
                    TaxRateMapper.mapToTaxRateDto(savedTaxRate), Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.UPDATED_TAX_RATE_SUCCESS_MSG));

        } catch (Exception e) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<TaxRateDto>> getAllTaxRate(Integer page, Integer size) {
        try {
            Page<TaxRateEntity> savedTaxRate = taxRateRepository.findAll(Utils.getPageRequest(page, size, MasterConstants.CREATED_AT));
            if (CommonUtil.isNullOrEmpty(savedTaxRate)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedTaxRate);

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.TAX_RATE.getDescription(),
                    savedTaxRate.stream().map(TaxRateMapper::mapToTaxRateDto).collect(Collectors.toList()),
                    Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteTaxRate(String taxRateId) {
        try {
            if (StringUtils.isBlank(taxRateId)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            TaxRateEntity savedTaxRateEntity = taxRateRepository.findById(taxRateId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedTaxRateEntity)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), String.format(Error.ERROR_NO_RECORD.getDescription(),
                        taxRateId));
            }

            if (!CommonUtil.isNullOrEmpty(savedTaxRateEntity.getTaxCategories())){
                throw new DuplicateRecordException(MasterConstants.DELETE_TAX_RATE_SUCCESS_MSG);
            }
            for (TaxCategoriesEntity taxCategory : savedTaxRateEntity.getTaxCategories()) {
                boolean taxRateExists = taxCategory.getTaxRate().stream()
                        .anyMatch(taxRate -> taxRate.getTaxRateId().equals(taxRateId));
                if (taxRateExists){
                    return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.TAX_RATE.getDescription(),
                            null, Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                                    MasterConstants.ERROR_TAX_RATE_SUCCESS_MSG));
                }
                taxCategory.getTaxRate().remove(savedTaxRateEntity);
                taxCategoriesRepository.save(taxCategory);
            }
            taxRateRepository.deleteById(taxRateId);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.TAX_RATE.getDescription(),
                    null, Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.DELETED_TAX_RATE_SUCCESS_MSG));
        } catch (RecordNotFoundException ex) {
            throw new RecordNotFoundException(ex.getMessage());
        }catch (DuplicateRecordException e){
            throw new DuplicateRecordException(MasterConstants.DELETE_TAX_RATE_SUCCESS_MSG);
        }catch (Exception e) {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, TaxRateDto> findTaxByIdentifier(String identifier) {
        try {
            TaxRateEntity savedTaxRateList = taxRateRepository.findByIdentifierIgnoreCase(identifier);
            if (CommonUtil.isNullOrEmpty(identifier)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(identifier, Domain.TAX_RATE.getDescription(),
                    TaxRateMapper.mapToTaxRateDto(savedTaxRateList), Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<TaxRateDto>> searchTaxRate(String query, TaxRateDto taxRateDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(query)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<TaxRateEntity> categoriesEntityList = taxRateRepository.findAll(TaxRateSpecification.getFilteredSpecification(query),
            		PageRequest.of(taxRateDto.getPage(), taxRateDto.getSize(), TaxRateMapper.createSort(taxRateDto)));
            if (CommonUtil.isNullOrEmpty(categoriesEntityList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(categoriesEntityList);

            return CommonRequestWrapperUtil.buildRequestWrapper(query, Domain.TAX_RATE.getDescription(),
                    categoriesEntityList.stream().map(TaxRateMapper::mapToTaxRateDto).collect(Collectors.toList()),
                    Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (RecordNotFoundException e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        } catch (Exception e) {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<TaxRateDto, List<TaxRateDto>> sortTaxRate(TaxRateDto taxRateDto) {
        try {
            if (CommonUtil.isNullOrEmpty(taxRateDto.getPage()) || CommonUtil.isNullOrEmpty(taxRateDto.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             Page<TaxRateEntity> taxRates = taxRateRepository.findAll(
                    PageRequest.of(taxRateDto.getPage(), taxRateDto.getSize(), TaxRateMapper.createSort(taxRateDto)));
            if (taxRates.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<TaxRateDto> sortedTaxRateDtos = taxRates.stream()
                    .map(TaxRateMapper::mapToTaxRateDto)
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(sortedTaxRateDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(taxRates);
            return CommonRequestWrapperUtil.buildRequestWrapper(taxRateDto, Domain.TAX_RATE.getDescription(),
                    sortedTaxRateDtos, Domain.TAX_RATE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<TaxRateDto>> getAllTaxRate() {
        try {
            List<TaxRateEntity> savedTaxRate = taxRateRepository.findAll(Sort.by(Sort.Direction.ASC, "identifier"));
            if (CommonUtil.isNullOrEmpty(savedTaxRate)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.TAX_RATE.getDescription(),
                    savedTaxRate.stream().map(TaxRateMapper::mapToTaxRateDto).collect(Collectors.toList()),
                    Domain.TAX_RATE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

}