package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.CurrencyExchangeDto;
import org.canivora.dto.SourceCurrencyDto;
import org.canivora.entity.CurrencyEntity;
import org.canivora.entity.CurrencyExchangeRateEntity;
import org.canivora.entity.SourceCurrencyMappingEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.MasterUncheckedBusinessException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CurrencyExchangeRateMapper;
import org.canivora.repository.CurrencyExchangeRateRepository;
import org.canivora.repository.CurrencyRepository;
import org.canivora.repository.SourceCurrencyMappingRepository;
import org.canivora.service.CurrencyExchangeRateService;
import org.canivora.specification.CurrencyExchangeSpecification;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.exception.*;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CurrencyExchangeRateServiceImpl implements CurrencyExchangeRateService {
    private final CurrencyExchangeRateRepository currencyExchangeRateRepository;
    private final SourceCurrencyMappingRepository sourceCurrencyMappingRepository;
    private final CurrencyRepository currencyRepository;
    @Override
    public RequestWrapperDTO<Object, CurrencyExchangeDto> addCurrencyExchange(CurrencyExchangeDto currency) {
        try {
            if (CommonUtil.isNullOrEmpty(currency.getTargetCurrency()) ) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            List<CurrencyEntity>  currencyEntity=currencyRepository.findByCode(currency.getTargetCurrency());
            if (CommonUtil.isNullOrEmpty(currencyEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
            }

            CurrencyExchangeRateEntity existExchangeRateEntity=currencyExchangeRateRepository.findByCurrencyCode(currency.getTargetCurrency());
           if (!CommonUtil.isNullOrEmpty(existExchangeRateEntity)) {
               throw new DuplicateRecordException(MasterConstants.DUPLICATE_CURRENCY_EXCHANGE_SUCCESS_MSG);
           }
            CurrencyEntity savedCurrency=currencyEntity.stream().findFirst().get();
            CurrencyExchangeRateEntity currencyExchangeRateEntity=currencyExchangeRateRepository.save(CurrencyExchangeRateMapper.mapToEntity(
                    currency, savedCurrency));
            if (CommonUtil.isNullOrEmpty(currencyExchangeRateEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(currency, Domain.CURRENCY.getDescription(),
                     CurrencyExchangeRateMapper.mapTODto(currencyExchangeRateEntity), Domain.CURRENCY.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_CURRENCY_EXCHANGE_SUCCESS_MSG));
        }catch (DuplicateRecordException e)
        {
            throw new DuplicateRecordException(MasterConstants.DUPLICATE_CURRENCY_EXCHANGE_SUCCESS_MSG);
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
    public RequestWrapperDTO<Object, List<CurrencyExchangeDto>> getAllCurrencyExchange( Integer page, Integer size) {
        try {
            Page<CurrencyExchangeRateEntity> currencyExchangeRateList = currencyExchangeRateRepository
                    .findAll(Utils.getPageRequest(page, size, MasterConstants.CREATED_AT));
            if (CommonUtil.isNullOrEmpty(currencyExchangeRateList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(currencyExchangeRateList);

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CURRENCY.getDescription(),
                    currencyExchangeRateList.stream()
                            .filter(exchangeRate -> !CommonUtil.isNullOrEmpty(exchangeRate.getCurrency())
                                    && exchangeRate.getCurrency().getStatus().equals(Boolean.TRUE))
                            .map(CurrencyExchangeRateMapper::mapTODto).collect(Collectors.toList()),
                     Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, CurrencyExchangeDto> getCurrencyExchangeById(String currencyExchangeId) {
        try {
            if (StringUtils.isBlank(currencyExchangeId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CurrencyExchangeRateEntity savedCurrencyExchangeRate = currencyExchangeRateRepository.findById(currencyExchangeId).
                    orElseThrow(() -> new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedCurrencyExchangeRate)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(currencyExchangeId, Domain.CURRENCY.getDescription(),
                    CurrencyExchangeRateMapper.mapTODto(savedCurrencyExchangeRate), Domain.CURRENCY.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<CurrencyExchangeDto, CurrencyExchangeDto> updateCurrencyExchange(CurrencyExchangeDto currency)   {
    try {
        if (StringUtils.isBlank(currency.getCurrencyExchangeId())) {
            throw new RecordNotFoundException();
        }
        CurrencyExchangeRateEntity existCurrencyExchangeRate = currencyExchangeRateRepository.findById(currency.getCurrencyExchangeId()).
                orElseThrow(() ->  new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription()));
        if (currency.getRate() !=null){
            existCurrencyExchangeRate.setRate(currency.getRate());
        }
        CurrencyExchangeRateEntity savedCurrencyExchangeRate=currencyExchangeRateRepository.save(existCurrencyExchangeRate);
        if (CommonUtil.isNullOrEmpty(savedCurrencyExchangeRate)) {
            throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CITY.getDescription()),
                    Error.ERROR_NO_RECORD.getCode());
        }
        return CommonRequestWrapperUtil.buildRequestWrapper(currency, Domain.CURRENCY.getDescription(),
                CurrencyExchangeRateMapper.mapTODto(savedCurrencyExchangeRate), Domain.CURRENCY.getDescription(),
                Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_CURRENCY_EXCHANGE_SUCCESS_MSG));
     }catch (RecordNotFoundException e)
    {
        throw new RecordNotFoundException();
    } catch (Exception e)
    {
        throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
    }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteCurrencyExchange(String currencyExchangeId) {
        try {
            if (StringUtils.isBlank(currencyExchangeId) ) {
                throw new NoRecordsFoundException();
            }
            CurrencyExchangeRateEntity currencyExchangeRate = currencyExchangeRateRepository.findById(currencyExchangeId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(currencyExchangeRate)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            currencyExchangeRateRepository.deleteById(currencyExchangeId);
             return CommonRequestWrapperUtil.buildRequestWrapper(currencyExchangeId, Domain.CURRENCY.getDescription(),
                    null, Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_CURRENCY_EXCHANGE_SUCCESS_MSG));
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException();
        } catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<SourceCurrencyDto, SourceCurrencyDto> mapSourceCurrency(SourceCurrencyDto sourceCurrency) {
        try {
            if (CommonUtil.isNullOrEmpty(sourceCurrency.getSourceCurrency()) ) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.CURRENCY.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            List<CurrencyEntity>  currencyEntity=currencyRepository.findByCode(sourceCurrency.getSourceCurrency());
            if (CommonUtil.isNullOrEmpty(currencyEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(sourceCurrency.getCurrencySourceId())){
                SourceCurrencyMappingEntity existSourceCurrency=sourceCurrencyMappingRepository.findById(sourceCurrency.getCurrencySourceId())
                        .orElseThrow(NoRecordsFoundException::new);
                if (CommonUtil.isNullOrEmpty(existSourceCurrency)) {
                    throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
                }
                existSourceCurrency.setCurrency(currencyEntity.stream().findFirst().get());
                existSourceCurrency.setSourceCurrency(sourceCurrency.getSourceCurrency());
                Date in = new Date();
                LocalDateTime updatedAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
                existSourceCurrency.setUpdatedAt(updatedAt);
                SourceCurrencyMappingEntity savedSourceCurrency=sourceCurrencyMappingRepository.save(existSourceCurrency);
                 return CommonRequestWrapperUtil.buildRequestWrapper(sourceCurrency, Domain.CURRENCY.getDescription(),
                        CurrencyExchangeRateMapper.mapToSourceCurrency(savedSourceCurrency), Domain.CURRENCY.getDescription(),
                         Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_SOURCE_CURRENCY_SUCCESS_MSG));
            }

           List<SourceCurrencyMappingEntity> sourceCurrencyMappingEntityList= sourceCurrencyMappingRepository.findAll();
            if (CommonUtil.isNullOrEmpty(sourceCurrencyMappingEntityList)) {
                sourceCurrencyMappingRepository.deleteAll();
                SourceCurrencyMappingEntity existSourceCurrency= new SourceCurrencyMappingEntity();
                existSourceCurrency.setCurrency(currencyEntity.stream().findFirst().get());
                existSourceCurrency.setSourceCurrency(sourceCurrency.getSourceCurrency());
                Date in = new Date();
                LocalDateTime updatedAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
                existSourceCurrency.setUpdatedAt(updatedAt);
                SourceCurrencyMappingEntity savedSourceCurrency=sourceCurrencyMappingRepository.save(existSourceCurrency);
                 return CommonRequestWrapperUtil.buildRequestWrapper(sourceCurrency, Domain.CURRENCY.getDescription(),
                         CurrencyExchangeRateMapper.mapToSourceCurrency(savedSourceCurrency),
                         Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.NOT_FOUND,
                                 MasterConstants.UPDATED_SOURCE_CURRENCY_SUCCESS_MSG));
            }
//            SourceCurrencyMappingEntity sourceCurrencyMappingEntity=new SourceCurrencyMappingEntity();
//            sourceCurrencyMappingEntity.setSourceCurrency(sourceCurrency.getSourceCurrency());
//            sourceCurrencyMappingEntity.setCurrency(currencyEntity.stream().findFirst().get());
//            SourceCurrencyMappingEntity savedSourceCurrency=sourceCurrencyMappingRepository.save(sourceCurrencyMappingEntity);
            return CommonRequestWrapperUtil.buildRequestWrapper(sourceCurrency, Domain.CURRENCY.getDescription(),
                    null, Domain.CURRENCY.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SOURCE_CURRENCY_EXCHANGE_FAILED_MSG));
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }catch (DuplicateRecordException e)
        {
            throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
        } catch (Exception ex) {

            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<SourceCurrencyDto>> getSourceCurrency() {
        try {
            List<SourceCurrencyMappingEntity> sourceCurrencyMappingEntityList= sourceCurrencyMappingRepository.findAll();
             if (CommonUtil.isNullOrEmpty(sourceCurrencyMappingEntityList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CURRENCY.getDescription(),
                    sourceCurrencyMappingEntityList.stream().map(CurrencyExchangeRateMapper::mapToSourceCurrency).collect(Collectors.toList()),
                     Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, CurrencyExchangeDto> getCurrencyExchangeByCode(String currencyCode) {
        try {
            if (StringUtils.isBlank(currencyCode) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CurrencyExchangeRateEntity savedCurrencyExchangeRate = currencyExchangeRateRepository.findByCurrencyCode(currencyCode);
            if (CommonUtil.isNullOrEmpty(savedCurrencyExchangeRate)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(currencyCode, Domain.CURRENCY.getDescription(),
                    CurrencyExchangeRateMapper.mapTODto(savedCurrencyExchangeRate), Domain.CURRENCY.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, CurrencyExchangeDto> convertCurrency(String sourceCurrency, String targetCurrency, BigDecimal rate) {
        try{
            if (rate.compareTo(BigDecimal.ZERO) < 0){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CurrencyExchangeRateEntity sourceCurrencyExchangeRate = currencyExchangeRateRepository.findByCurrencyCode(sourceCurrency);
            if (CommonUtil.isNullOrEmpty(sourceCurrencyExchangeRate)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CurrencyExchangeRateEntity targetCurrencyExchangeRate = currencyExchangeRateRepository.findByCurrencyCode(targetCurrency);
            if (CommonUtil.isNullOrEmpty(targetCurrencyExchangeRate)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            BigDecimal amountInUSD = rate.divide(sourceCurrencyExchangeRate.getRate(), 2, RoundingMode.HALF_UP);

             BigDecimal calculatedAmount = amountInUSD.multiply(targetCurrencyExchangeRate.getRate());
             CurrencyExchangeDto currencyExchange=new CurrencyExchangeDto();
            currencyExchange.setSourceCurrency(sourceCurrency);
            currencyExchange.setTargetCurrency(targetCurrency);
            String formattedAmount = String.format("%.2f", calculatedAmount);
            currencyExchange.setRate(new BigDecimal(formattedAmount));
            return CommonRequestWrapperUtil.buildRequestWrapper(sourceCurrency, Domain.CURRENCY.getDescription(),
                    currencyExchange, Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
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
    public RequestWrapperDTO<String, List<CurrencyExchangeDto>> searchCurrencyExchange(String currencyQuery, 
    		CurrencyExchangeDto currencyDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(currencyQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<CurrencyExchangeRateEntity> sourceCurrencyMappingEntityList = currencyExchangeRateRepository.
                    findAll(CurrencyExchangeSpecification.getFilteredSpecification(currencyQuery),
                    		PageRequest.of(currencyDto.getPage(), currencyDto.getSize(), CurrencyExchangeRateMapper.createSort(currencyDto)));
            if (CommonUtil.isNullOrEmpty(sourceCurrencyMappingEntityList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(sourceCurrencyMappingEntityList);
            List<CurrencyExchangeDto> currencyList = sourceCurrencyMappingEntityList
            		.stream().map(CurrencyExchangeRateMapper::mapTODto).collect(Collectors.toList());
            List<CurrencyExchangeDto> result = sortCurrencyExchangeDtos(currencyList, currencyDto);
            return CommonRequestWrapperUtil.buildRequestWrapper(currencyQuery, Domain.CURRENCY.getDescription(),
            		result, Domain.CURRENCY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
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
    public RequestWrapperDTO<CurrencyExchangeDto, List<CurrencyExchangeDto>> sortCurrencyExchange(CurrencyExchangeDto currency) {
        try {
            if (CommonUtil.isNullOrEmpty(currency.getPage()) || CommonUtil.isNullOrEmpty(currency.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<CurrencyExchangeRateEntity> savedLocaleList = currencyExchangeRateRepository.findAll(
                    PageRequest.of(currency.getPage(), currency.getSize(), CurrencyExchangeRateMapper.createSort(currency)));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            
            List<CurrencyExchangeDto> currencyDto = savedLocaleList.stream()
                   .map(CurrencyExchangeRateMapper::mapTODto).collect(Collectors.toList());
            List<CurrencyExchangeDto> result = sortCurrencyExchangeDtos(currencyDto, currency);

            if (CommonUtil.isNullOrEmpty(result)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(currency, Domain.CURRENCY.getDescription(),
            		result, Domain.CURRENCY.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }
    
    private List<CurrencyExchangeDto> sortCurrencyExchangeDtos(List<CurrencyExchangeDto> currencyDto, CurrencyExchangeDto currency) {
        return currencyDto.stream()
            .sorted((e1, e2) -> {
                // Check if both rate and target currency are null
                if (currency.getRate() == null && currency.getTargetCurrency() == null) {
                    return 0; // or you can compare by their original order if needed
                }

                // Condition based on currency rate
                if (currency.getRate() != null) {
                    if (currency.getRate().compareTo(BigDecimal.ZERO) == 0) {
                        // Sort ascending by rate if rate is 0
                        return Comparator.comparing(CurrencyExchangeDto::getRate, Comparator.nullsLast(Comparator.naturalOrder()))
                            .compare(e1, e2);
                    } else if (currency.getRate().compareTo(BigDecimal.ZERO) > 0) {
                        // Sort descending by rate if rate is greater than 0
                        return Comparator.comparing(CurrencyExchangeDto::getRate, Comparator.nullsLast(Comparator.naturalOrder()))
                            .reversed()
                            .compare(e1, e2);
                    }
                }

                // Fallback to target currency sorting if the rate is not applicable
                String targetCurrency1 = e1.getTargetCurrency() != null ? e1.getTargetCurrency().toLowerCase() : "z";
                String targetCurrency2 = e2.getTargetCurrency() != null ? e2.getTargetCurrency().toLowerCase() : "z";

                // Compare first character based on target currency sorting
                int comparison = Character.compare(
                    targetCurrency1.charAt(0),
                    targetCurrency2.charAt(0)
                );

                // Check for sorting order based on target currency condition
                if (currency.getTargetCurrency() != null && "DESC".equalsIgnoreCase(currency.getTargetCurrency())) {
                        comparison = -comparison; // Reverse the comparison for DESC
                    }
                

                return comparison;
            })
            .collect(Collectors.toList());
    }

}
