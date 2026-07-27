package org.canivora.mapper;

import lombok.RequiredArgsConstructor;
import org.canivora.repository.CountryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.canivora.dto.CurrencyExchangeDto;
import org.canivora.dto.SourceCurrencyDto;
import org.canivora.entity.CountryEntity;
import org.canivora.entity.CurrencyEntity;
import org.canivora.entity.CurrencyExchangeRateEntity;
import org.canivora.entity.SourceCurrencyMappingEntity;
import org.canivora.utils.CommonUtil;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
@Component
@RequiredArgsConstructor
public class CurrencyExchangeRateMapper {
    private static CountryRepository countryRepository;

    @Autowired
    public CurrencyExchangeRateMapper(CountryRepository countryRepository) {
        CurrencyExchangeRateMapper.countryRepository=countryRepository;
    }

    public static CurrencyExchangeRateEntity mapToEntity(CurrencyExchangeDto currency, CurrencyEntity savedCurrency) {
        CurrencyExchangeRateEntity currencyExchangeEntity=new CurrencyExchangeRateEntity();
        currencyExchangeEntity.setRate(currency.getRate());
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        currencyExchangeEntity.setCreatedAt(createdAt);
        currencyExchangeEntity.setUpdatedAt(createdAt);
        currencyExchangeEntity.setCurrency(savedCurrency);
        return currencyExchangeEntity;
    }


    public static CurrencyExchangeDto mapTODto(CurrencyExchangeRateEntity currency) {
        CurrencyExchangeDto currencyExchangeEntity=new CurrencyExchangeDto();
        currencyExchangeEntity.setCurrencyExchangeId(currency.getCurrencyExchangeId());
        currencyExchangeEntity.setTargetCurrency(currency.getCurrency().getName().concat(" - ")
                .concat(currency.getCurrency().getCode()));
        currencyExchangeEntity.setRate(currency.getRate());
     //  currencyExchangeEntity.setSourceCurrency(currency.getSourceCurrency());
        return currencyExchangeEntity;
    }


    public static SourceCurrencyDto mapToSourceCurrency(SourceCurrencyMappingEntity sourceCurrencyMappingEntity) {
        SourceCurrencyDto sourceCurrencyDto=new SourceCurrencyDto();
        sourceCurrencyDto.setCurrencySourceId(sourceCurrencyMappingEntity.getCurrencySourceId());
        sourceCurrencyDto.setSourceCurrency(sourceCurrencyMappingEntity.getSourceCurrency());
        sourceCurrencyDto.setCurrencyId(sourceCurrencyMappingEntity.getCurrency().getCurrencyId());
        if (!CommonUtil.isNullOrEmpty(sourceCurrencyMappingEntity.getCurrency())){
              List<CountryEntity> countryEntity=countryRepository.findByCurrencyCurrencyId(sourceCurrencyMappingEntity.getCurrency().getCurrencyId());
             if (!CommonUtil.isNullOrEmpty(countryEntity)){
                 sourceCurrencyDto.setCountryId(countryEntity.get(0).getCountryId());
         }
        }
        return sourceCurrencyDto;
    }

    public static Sort createSort(CurrencyExchangeDto currency) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(currency.getCurrencyExchangeId())){
            if (currency.getCurrencyExchangeId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (currency.getCurrencyExchangeId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        // Utils.addSortOrder(orders, "targetCurrency", currency.getTargetCurrency());
        //Utils.addSortOrder(orders, "sourceCurrency", currency.getSourceCurrency());
		/*
		 * if (currency.getRate() != null) { int rateCompare =
		 * currency.getRate().compareTo(BigDecimal.ZERO); if (rateCompare == 0) {
		 * orders.add(Sort.Order.asc("rate")); } else if (rateCompare == 1) {
		 * orders.add(Sort.Order.desc("rate")); } }
		 */
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
