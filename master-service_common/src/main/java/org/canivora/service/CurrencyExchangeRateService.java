package org.canivora.service;

import org.canivora.dto.CurrencyExchangeDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.SourceCurrencyDto;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;
@Validated
public interface CurrencyExchangeRateService {
    RequestWrapperDTO<Object, CurrencyExchangeDto> addCurrencyExchange(CurrencyExchangeDto currency);
    RequestWrapperDTO<Object, List<CurrencyExchangeDto>>  getAllCurrencyExchange( Integer page, Integer size);
    RequestWrapperDTO<String, CurrencyExchangeDto>  getCurrencyExchangeById(String currencyExchangeId);
    RequestWrapperDTO<CurrencyExchangeDto, CurrencyExchangeDto>  updateCurrencyExchange(CurrencyExchangeDto currency);
    RequestWrapperDTO<String, Object>  deleteCurrencyExchange(String currencyExchangeId);
    RequestWrapperDTO<SourceCurrencyDto, SourceCurrencyDto> mapSourceCurrency(SourceCurrencyDto sourceCurrency);
    RequestWrapperDTO<Object, List<SourceCurrencyDto>> getSourceCurrency();
    RequestWrapperDTO<String, CurrencyExchangeDto> getCurrencyExchangeByCode(String currencyCode);
    RequestWrapperDTO<String, CurrencyExchangeDto> convertCurrency(String sourceCurrency, String targetCurrency, BigDecimal rate);
    RequestWrapperDTO<String, List<CurrencyExchangeDto>> searchCurrencyExchange(String currencyQuery, 
    		CurrencyExchangeDto currencyDto, Integer page, Integer size);
    RequestWrapperDTO<CurrencyExchangeDto, List<CurrencyExchangeDto>> sortCurrencyExchange(CurrencyExchangeDto currency);
}
