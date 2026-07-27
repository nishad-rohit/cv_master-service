package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.TaxCategoryDto;
import org.canivora.dto.TaxRateDto;
import org.canivora.entity.TaxCategoriesEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.TaxCategoryMapper;
import org.canivora.repository.TaxCategoriesRepository;
import org.canivora.repository.TaxRateRepository;
import org.canivora.service.TaxCategoryService;
import org.canivora.utils.Utils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TaxCategoryServiceImpl implements TaxCategoryService {
    private final TaxCategoriesRepository taxCategoriesRepository;
    private final TaxRateRepository taxRateRepository;

    @Override
    public RequestWrapperDTO<TaxCategoryDto, TaxCategoryDto> addTaxCategory(TaxCategoryDto taxCategoryDto) {
     try {
            if (isTaxCategoryDtoInvalidToCreate(taxCategoryDto)){
                throw new CustomGlobalException(Error.ERROR_CREATE.getDescription(), Error.ERROR_CREATE.getCode());
            }

         TaxCategoriesEntity taxCategoriesEntity=taxCategoriesRepository.findByNameIgnoreCaseAndIsDeleted(taxCategoryDto.getName(),
                 Boolean.FALSE);
         if (!CommonUtil.isNullOrEmpty(taxCategoriesEntity)) {
             throw new DuplicateRecordException(MasterConstants.DUPLICATE_TAX_CATEGORY_SUCCESS_MSG);
         }
             List<TaxCategoriesEntity> existInventorySources=taxCategoriesRepository.findByCodeAndIsDeleted(taxCategoryDto.getCode(),
                     Boolean.FALSE);
            if (!CommonUtil.isNullOrEmpty(existInventorySources)) {
                throw new DuplicateRecordException(MasterConstants.DUPLICATE_TAX_CATEGORY_SUCCESS_MSG);
            }
            TaxCategoriesEntity savedTaxCategories=taxCategoriesRepository.save(TaxCategoryMapper.mapToTaxCategoryEntity(taxCategoryDto,
                    taxRateRepository));
            if (CommonUtil.isNullOrEmpty(savedTaxCategories)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), ""), Error.ERROR_CREATE.getCode());
            }

         return CommonRequestWrapperUtil.buildRequestWrapper(taxCategoryDto, Domain.TAX_CATEGORY.getDescription(),
                 TaxCategoryMapper.mapToTaxCategoryDto(savedTaxCategories), Domain.TAX_CATEGORY.getDescription(),
                 Utils.getStatus(HttpStatus.OK,
                         MasterConstants.ADDED_TAX_CATEGORY_SUCCESS_MSG));
       }catch (DuplicateRecordException ex){
         throw new DuplicateRecordException(MasterConstants.DUPLICATE_TAX_CATEGORY_SUCCESS_MSG);
        }catch (CustomGlobalException e){
         throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), ""), Error.ERROR_CREATE.getCode());

     }
    }

    @Override
    public RequestWrapperDTO<String, TaxCategoryDto> getTaxCategory(String taxCategoryId) {
        try {
            Optional<TaxCategoriesEntity> savedTaxCategoryList = taxCategoriesRepository.findById(taxCategoryId);
            if (savedTaxCategoryList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(taxCategoryId, Domain.TAX_CATEGORY.getDescription(),
                    TaxCategoryMapper.mapToTaxCategoryDto(savedTaxCategoryList.get()), Domain.TAX_CATEGORY.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<TaxCategoryDto, TaxCategoryDto> updateTaxCategory(TaxCategoryDto taxCategoryDto) {
        try {
            Optional<TaxCategoriesEntity> existTaxCategoryList = taxCategoriesRepository.findById(taxCategoryDto.getTaxId());
            if (existTaxCategoryList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<TaxCategoriesEntity> existInventorySources=taxCategoriesRepository.findByCodeAndIsDeleted(taxCategoryDto.getCode(),
                    Boolean.FALSE);
            if (!existInventorySources.isEmpty() && existInventorySources.size()>1) {
                throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
            }
            TaxCategoriesEntity savedTaxCategory = taxCategoriesRepository.save(TaxCategoryMapper.mapToUpdateTaxCategory(existTaxCategoryList.get(),
                    taxCategoryDto, taxRateRepository));
            if (CommonUtil.isNullOrEmpty(savedTaxCategory)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(taxCategoryDto, Domain.TAX_CATEGORY.getDescription(),
                    TaxCategoryMapper.mapToTaxCategoryDto(savedTaxCategory), Domain.TAX_CATEGORY.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_TAX_CATEGORY_SUCCESS_MSG));
         }catch (RecordNotFoundException ex)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        } catch (DuplicateRecordException ex){
            throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
        }catch (Exception e) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<TaxCategoryDto>> getAllTaxCategory(Integer page, Integer size) {
        try {
            Page<TaxCategoriesEntity> savedTaxCategoryList = taxCategoriesRepository.findByIsDeleted(Boolean.FALSE,
                    Utils.getPageRequest(page, size, MasterConstants.TAX_CATEGORY_ID));
            if (CommonUtil.isNullOrEmpty(savedTaxCategoryList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedTaxCategoryList);

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.TAX_CATEGORY.getDescription(),
                    savedTaxCategoryList.stream().map(TaxCategoryMapper::mapToTaxCategoryDto).collect(Collectors.toList()),
                    Domain.TAX_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
         } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteTaxCategory(String inventorySourcesId) {
        try {
            if (StringUtils.isBlank(inventorySourcesId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            TaxCategoriesEntity savedTaxCategoryEntity = taxCategoriesRepository.findById(inventorySourcesId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedTaxCategoryEntity)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), String.format(Error.ERROR_NO_RECORD.getDescription(),
                        inventorySourcesId));
            }
            savedTaxCategoryEntity.setIsDeleted(Boolean.TRUE);
            TaxCategoriesEntity setDeletedTaxCategoryEntity = taxCategoriesRepository.save(savedTaxCategoryEntity);
            if (CommonUtil.isNullOrEmpty(setDeletedTaxCategoryEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), String.format(Error.ERROR_INVALID_REQ.getDescription(),
                        inventorySourcesId));
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(inventorySourcesId, Domain.TAX_CATEGORY.getDescription(),
                    null, Domain.TAX_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_TAX_CATEGORY_SUCCESS_MSG));

        } catch (RecordNotFoundException ex)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        } catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, TaxRateDto> getTaxCategoryByName(String taxCategoryName) {
        try {
           TaxCategoriesEntity savedTaxCategory = taxCategoriesRepository.findByNameIgnoreCaseAndIsDeleted(taxCategoryName, Boolean.FALSE);
            if (CommonUtil.isNullOrEmpty(savedTaxCategory)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(taxCategoryName, Domain.TAX_CATEGORY.getDescription(),
                    TaxCategoryMapper.mapToTaxRate(savedTaxCategory), Domain.TAX_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<TaxCategoryDto>> searchTaxCategory(String currencyQuery, 
    		TaxCategoryDto taxRateDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(currencyQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<TaxCategoriesEntity> categoriesEntityList= taxCategoriesRepository.searchTaxCategory(currencyQuery,
            		PageRequest.of(taxRateDto.getPage(), taxRateDto.getSize(), TaxCategoryMapper.createSort(taxRateDto)));
            if (CommonUtil.isNullOrEmpty(categoriesEntityList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(categoriesEntityList);

            return CommonRequestWrapperUtil.buildRequestWrapper(currencyQuery, Domain.TAX_CATEGORY.getDescription(),
                    categoriesEntityList.stream().map(TaxCategoryMapper::mapToTaxCategoryDto).collect(Collectors.toList()),
                    Domain.TAX_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<TaxCategoryDto, List<TaxCategoryDto>> sortTaxCategory(TaxCategoryDto taxRateDto) {
        try {
            if (CommonUtil.isNullOrEmpty(taxRateDto.getPage()) || CommonUtil.isNullOrEmpty(taxRateDto.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<TaxCategoriesEntity> taxRates = taxCategoriesRepository.findAll(
                    PageRequest.of(taxRateDto.getPage(), taxRateDto.getSize(), TaxCategoryMapper.createSort(taxRateDto)));
            if (taxRates.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<TaxCategoryDto> sortedTaxRateDtos = taxRates.stream()
                    .map(TaxCategoryMapper::mapToTaxCategoryDto)
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(sortedTaxRateDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(taxRates);
            return CommonRequestWrapperUtil.buildRequestWrapper(taxRateDto, Domain.TAX_CATEGORY.getDescription(),
                    sortedTaxRateDtos, Domain.TAX_CATEGORY.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    private boolean isTaxCategoryDtoInvalidToCreate(TaxCategoryDto taxCategoryDto) {
        return  taxCategoryDto==null || CommonUtil.isNullOrEmpty(taxCategoryDto.getName()) ||
                CommonUtil.isNullOrEmpty(taxCategoryDto.getCode()) ;
    }
}
