package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.CurrencyBuilder;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.Currency;
import org.canivora.entity.CurrencyEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.MasterUncheckedBusinessException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CurrencyMapper;
import org.canivora.repository.CurrencyRepository;
import org.canivora.service.CurrencyService;
import org.canivora.specification.CurrencySpecification;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.SequencePrefix;
import org.canivora.exception.*;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class CurrencyServiceImpl implements CurrencyService {
    private final CurrencyRepository currencyRepository;
    @Override
    public RequestWrapperDTO<Currency, CurrencyBuilder> addCurrency(Currency currency) {
         try {
            if (CommonUtil.isNullOrEmpty(currency) || StringUtils.isBlank(currency.getName()) ) {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
            List<CurrencyEntity> currencyName=currencyRepository.findByNameIgnoreCaseAndStatus(currency.getName(), Boolean.TRUE);
            if (!CommonUtil.isNullOrEmpty(currencyName)) {
                throw new DuplicateRecordException(MasterConstants.DUPLICATE_CURRENCY_NAME_IN_REQUEST);
            }
           List<CurrencyEntity> currencyCode=currencyRepository.findByCodeAndStatus(currency.getCode(), Boolean.TRUE);
            if (!CommonUtil.isNullOrEmpty(currencyCode)) {
                throw new DuplicateRecordException(MasterConstants.DUPLICATE_CURRENCY_IN_REQUEST);
            }
            CurrencyEntity addedCurrency = currencyRepository.save(CurrencyMapper.mapToCurrencyEntity(currency));
            if (CommonUtil.isNullOrEmpty(addedCurrency)) {
                throw new MasterUncheckedBusinessException(
                        String.format(Error.ERROR_CREATE.getDescription(), Domain.CURRENCY.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
              return CommonRequestWrapperUtil.buildRequestWrapper(currency, Domain.CURRENCY.getDescription(),
                     CurrencyMapper.mapToCurrencyBuilder(addedCurrency), Domain.CURRENCY.getDescription(),
                      Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_CURRENCY_SUCCESS_MSG));
         }catch (DuplicateRecordException e) {
            throw new DuplicateRecordException(e.getMessage());
        }  catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(ex.getCause().getMessage(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<CurrencyBuilder>> getAllCurrencies() {
        try {
        List<CurrencyEntity> currencies = currencyRepository.findByStatus(Boolean.TRUE, Sort.by(Sort.Direction.DESC, MasterConstants.CREATED_AT));
        if (CommonUtil.isNullOrEmpty(currencies)){
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        if (CommonUtil.isNullOrEmpty(currencies)) {
            throw new NoRecordsFoundException();
        }
        return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CURRENCY.getDescription(),
                currencies.stream().map(CurrencyMapper::mapToCurrencyBuilder).collect(Collectors.toList()),
                Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }catch (RecordNotFoundException e){
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<CurrencyBuilder>> getAllActiveCurrencies(Integer page, Integer size) {
        try {
            Page<CurrencyEntity> currencies = currencyRepository.findByStatus(Boolean.TRUE, Utils.getPageRequest(page, size,
                    MasterConstants.CREATED_AT));
            if (CommonUtil.isNullOrEmpty(currencies)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(currencies);

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CURRENCY.getDescription(),
                    currencies.stream().map(CurrencyMapper::mapToCurrencyBuilder).collect(Collectors.toList()),
                    Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }catch (RecordNotFoundException e){
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<CurrencyBuilder>> getAllActiveCurrencies() {
        List<CurrencyBuilder> currencies = currencyRepository.findByStatus(Boolean.TRUE, Sort.by(Sort.Direction.ASC,
                        MasterConstants.NAME))
                .stream().map(CurrencyMapper::mapToCurrencyBuilder)
                .collect(Collectors.toList());
        if (CommonUtil.isNullOrEmpty(currencies)) {
            throw new NoRecordsFoundException();
        }
      currencies.sort(Comparator.comparing(c -> c.getName().toLowerCase()));
        return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CURRENCY.getDescription(),
                currencies, Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
    }

    @Override
    public RequestWrapperDTO<String, CurrencyBuilder> getCurrencyById(String currencyId) {
        if (StringUtils.isBlank(currencyId) || !isCurrencyIdValid(currencyId)) {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
        Optional<CurrencyEntity> currencyEntity = currencyRepository.findByCurrencyIdAndStatus(currencyId, Boolean.TRUE);
        if (currencyEntity.isEmpty()) {
            throw new NoRecordsFoundException();
        }
         return CommonRequestWrapperUtil.buildRequestWrapper(currencyId, Domain.CURRENCY.getDescription(),
                CurrencyMapper.mapToCurrencyBuilder(currencyEntity.get()), Domain.CURRENCY.getDescription(),
                 Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
    }

    @Override
    public RequestWrapperDTO<Object, List<CurrencyBuilder>> getFilteredCurrencies(Currency currency) {
        if (CommonUtil.isNullOrEmpty(currency)) {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
        Specification<CurrencyEntity> currencySpecification = CurrencySpecification.getFilteredSpecification(currency);
        List<CurrencyEntity> currencyEntities = currencyRepository.findAll(currencySpecification);
        if (CommonUtil.isNullOrEmpty(currencyEntities)) {
            throw new NoRecordsFoundException();
        }
         return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CURRENCY.getDescription(),
                currencyEntities.stream().map(CurrencyMapper::mapToCurrencyBuilder).collect(Collectors.toList()),
                 Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
    }

    @Override
    public RequestWrapperDTO<Currency, CurrencyBuilder> updateCurrency(Currency currency) {
        try {
            if (StringUtils.isNotBlank(currency.getCurrencyId()) && isCurrencyIdValid(currency.getCurrencyId())) {
                Optional<CurrencyEntity> currencyEntity = currencyRepository.findByCurrencyIdAndStatus(currency.getCurrencyId(), Boolean.TRUE);
                if (currencyEntity.isEmpty()) {
                    throw new NoRecordsFoundException();
                }
                List<CurrencyEntity> currencyName=currencyRepository.findByNameIgnoreCaseAndStatus(currency.getName(), Boolean.TRUE);
                List<CurrencyEntity> currencyCode=currencyRepository.findByCodeAndStatus(currency.getCode(), Boolean.TRUE);
                  boolean checkCode=currencyCode.stream().
                        anyMatch(localeEntity1 -> localeEntity1.getCode().equals(currency.getCode())
                                && !localeEntity1.getCurrencyId().equals(currency.getCurrencyId()));

                boolean checkName=currencyName.stream().
                        anyMatch(localeEntity1 -> localeEntity1.getName().equals(currency.getName())
                                && !localeEntity1.getCurrencyId().equals(currency.getCurrencyId()));
                if (checkCode || checkName )  {
                    throw new DuplicateRecordException(MasterConstants.DUPLICATE_CURRENCY_IN_REQUEST);
                }
                CurrencyEntity updatedCurrency = currencyRepository.save(CurrencyMapper.compareToUpdateCurrency(currency, currencyEntity.get()));
                if (CommonUtil.isNullOrEmpty(updatedCurrency)) {
                    throw new MasterUncheckedBusinessException(
                            String.format(Error.ERROR_UPDATE.getDescription(), Domain.CURRENCY.getDescription()),
                            Error.ERROR_UPDATE.getCode());
                }
                 return CommonRequestWrapperUtil.buildRequestWrapper(currency, Domain.CURRENCY.getDescription(),
                        CurrencyMapper.mapToCurrencyBuilder(updatedCurrency), Domain.CURRENCY.getDescription(),
                         Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_CURRENCY_SUCCESS_MSG));
            } else {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(),
                         Error.ERROR_INVALID_REQ.getCode());
            }
        } catch (RecordNotFoundException e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        } catch (DuplicateRecordException e) {
            throw new DuplicateRecordException(MasterConstants.DUPLICATE_CURRENCY_IN_REQUEST);
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase((CharSequence) ((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteCurrency(String currencyId) {
        try{
            if (StringUtils.isBlank(currencyId) || !isCurrencyIdValid(currencyId)) {
                throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
            Optional<CurrencyEntity> currencyEntity = currencyRepository.findByCurrencyIdAndStatus(currencyId, Boolean.TRUE);
            if (currencyEntity.isEmpty()) {
                throw new RecordNotFoundException();
            }
            currencyEntity.get().setStatus(Boolean.FALSE);
            currencyEntity.get().setUpdatedAt(new Date());
            CurrencyEntity deletedCurrency = currencyRepository.save(currencyEntity.get());
            if (CommonUtil.isNullOrEmpty(deletedCurrency)) {
                throw new MasterUncheckedBusinessException(String.format(Error.ERROR_DELETE.getDescription(),
                        Domain.CURRENCY.getDescription()), Error.ERROR_DELETE.getCode());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(currencyId, Domain.CURRENCY.getDescription(),
                    null, Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_CURRENCY_SUCCESS_MSG));
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new MasterUncheckedBusinessException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<CurrencyBuilder>> searchCurrency(String currencyQuery, 
    		CurrencyBuilder sourceCurrency, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(currencyQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<CurrencyEntity> currencyEntities= currencyRepository.searchCurrency(currencyQuery, PageRequest.of(sourceCurrency.getPage(),
            		sourceCurrency.getSize(), CurrencyMapper.createSort(sourceCurrency)));
            if (CommonUtil.isNullOrEmpty(currencyEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(currencyEntities);

            return CommonRequestWrapperUtil.buildRequestWrapper(currencyQuery, Domain.CHANNEL.getDescription(),
                    currencyEntities.stream()
                            .filter(currencyEntity -> currencyEntity.getStatus().equals(Boolean.TRUE))
                            .map(CurrencyMapper::mapToCurrencyBuilder).collect(Collectors.toList()),
                    Domain.CHANNEL.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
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
    public RequestWrapperDTO<CurrencyBuilder, List<CurrencyBuilder>> sortCurrency(CurrencyBuilder sourceCurrency) {
        try {
            if (CommonUtil.isNullOrEmpty(sourceCurrency.getPage()) || CommonUtil.isNullOrEmpty(sourceCurrency.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            /*Page<CurrencyEntity> savedLocaleList1 = currencyRepository.findAll(
                    PageRequest.of(sourceCurrency.getPage(), sourceCurrency.getSize(), CurrencyMapper.createSort(sourceCurrency)));*/
            Page<CurrencyEntity> savedLocaleList = currencyRepository.findByStatus(Boolean.TRUE,
                    PageRequest.of(sourceCurrency.getPage(), sourceCurrency.getSize(), CurrencyMapper.createSort(sourceCurrency)));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<CurrencyBuilder> currencyDto = savedLocaleList.stream().
                    filter(currencyEntity -> currencyEntity.getStatus().equals(Boolean.TRUE)).
            map(CurrencyMapper::mapToCurrencyBuilder).collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(currencyDto)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(sourceCurrency, Domain.CURRENCY.getDescription(),
                    currencyDto, Domain.CURRENCY.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }


    private boolean isCurrencyIdValid(String currencyId) {
        return StringUtils.contains(currencyId, SequencePrefix.CUR.toString());
    }
    public boolean isPositive(BigDecimal value) {
        return value.compareTo(BigDecimal.ZERO) > 0;
    }
}
