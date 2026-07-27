package org.canivora.service;

import org.springframework.validation.annotation.Validated;
import org.canivora.builder.CurrencyBuilder;
import org.canivora.dto.Currency;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;
@Validated
public interface CurrencyService {

    RequestWrapperDTO<Currency, CurrencyBuilder> addCurrency(Currency currency);
    RequestWrapperDTO<Object, List<CurrencyBuilder>> getAllCurrencies();
    RequestWrapperDTO<Object, List<CurrencyBuilder>>  getAllActiveCurrencies(Integer page, Integer size);
    RequestWrapperDTO<Object, List<CurrencyBuilder>>  getAllActiveCurrencies();

    RequestWrapperDTO<String, CurrencyBuilder> getCurrencyById(String currencyId);
    RequestWrapperDTO<Object, List<CurrencyBuilder>> getFilteredCurrencies(Currency currency);
    RequestWrapperDTO<Currency, CurrencyBuilder> updateCurrency(Currency country);
    RequestWrapperDTO<String, Object>  deleteCurrency(String code);
    RequestWrapperDTO<String, List<CurrencyBuilder>> searchCurrency(String currencyQuery, CurrencyBuilder sourceCurrency, Integer page, Integer size);

    RequestWrapperDTO<CurrencyBuilder, List<CurrencyBuilder>> sortCurrency(CurrencyBuilder sourceCurrency);
}
