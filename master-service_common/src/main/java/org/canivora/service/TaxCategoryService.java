package org.canivora.service;

import org.canivora.dto.TaxCategoryDto;
import org.canivora.dto.TaxRateDto;
import org.canivora.dto.*;

import java.util.List;

public interface TaxCategoryService {
    RequestWrapperDTO<TaxCategoryDto, TaxCategoryDto> addTaxCategory(TaxCategoryDto taxCategoryDto);
    RequestWrapperDTO<String, TaxCategoryDto> getTaxCategory(String code);
    RequestWrapperDTO<TaxCategoryDto, TaxCategoryDto> updateTaxCategory(TaxCategoryDto taxCategoryDto);
    RequestWrapperDTO<Object, List<TaxCategoryDto>> getAllTaxCategory(Integer page, Integer size);
    RequestWrapperDTO<String, Object> deleteTaxCategory(String taxCategoryId);
    RequestWrapperDTO<String, TaxRateDto> getTaxCategoryByName(String taxCategoryName);
    RequestWrapperDTO<String, List<TaxCategoryDto>> searchTaxCategory(String taxCategoryQuery, TaxCategoryDto taxRateDto, Integer page, Integer size);
    RequestWrapperDTO<TaxCategoryDto, List<TaxCategoryDto>> sortTaxCategory(TaxCategoryDto taxRateDto);
}
