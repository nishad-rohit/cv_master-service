package org.canivora.service;

import org.springframework.validation.annotation.Validated;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.TaxRateDto;

import java.util.List;
@Validated
public interface TaxRateService {
    RequestWrapperDTO<TaxRateDto, TaxRateDto> addTaxRate(TaxRateDto taxRateDto);
    RequestWrapperDTO<String, TaxRateDto> getTaxRateById(String code);
    RequestWrapperDTO<TaxRateDto, TaxRateDto> updateTaxRate(TaxRateDto taxRateDto);
    RequestWrapperDTO<Object, List<TaxRateDto>> getAllTaxRate(Integer page, Integer size);
    RequestWrapperDTO<String, Object> deleteTaxRate(String inventorySourcesId);
    RequestWrapperDTO<String, TaxRateDto> findTaxByIdentifier(String identifier);
    RequestWrapperDTO<String, List<TaxRateDto>> searchTaxRate(String query, TaxRateDto taxRateDto, Integer page, Integer size);

    RequestWrapperDTO<TaxRateDto, List<TaxRateDto>> sortTaxRate(TaxRateDto taxRateDto);

    RequestWrapperDTO<Object, List<TaxRateDto>> getAllTaxRate();
}
