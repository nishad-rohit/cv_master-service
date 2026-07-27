package org.canivora.service;

import org.canivora.dto.FlatRateDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;

public interface FlatRateService {
    RequestWrapperDTO<FlatRateDto, FlatRateDto> addFlatRate(FlatRateDto flatRate);
    RequestWrapperDTO<Object, List<FlatRateDto>> getAllFlatRate(int page, int size);
    RequestWrapperDTO<String, FlatRateDto> getFlatRateById(String flatRateId);
    RequestWrapperDTO<FlatRateDto, FlatRateDto> updateFlatRate(FlatRateDto flatRateDto);
    RequestWrapperDTO<Object, String> deleteFlatRate(String flatRateId);
    RequestWrapperDTO<String, FlatRateDto> getFlatRateByCityName(String cityName);

    RequestWrapperDTO<FlatRateDto, List<FlatRateDto>> sortFlatRates(FlatRateDto flatRateDto, int page, int size);
	RequestWrapperDTO<FlatRateDto, List<FlatRateDto>> filterShippingMethods(FlatRateDto filterDto, int page, int size);
	RequestWrapperDTO<String, List<FlatRateDto>> searchShippingMethod(String shippingMethodQuery, FlatRateDto flatRateDto, int page, int size);
}
