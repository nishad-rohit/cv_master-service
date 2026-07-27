package org.canivora.service;

import org.canivora.builder.CityBuilder;
import org.canivora.dto.CityDto;
import org.canivora.dto.RequestWrapperDTO;
import org.springframework.validation.annotation.Validated;

import java.util.List;
@Validated
public interface CityService {
	RequestWrapperDTO<CityDto, CityBuilder> addCity(CityDto city);
	RequestWrapperDTO<Object, List<CityBuilder>> addCities(List<CityDto> cities);
	RequestWrapperDTO<String, CityBuilder> getCityById(String code);
	RequestWrapperDTO<Object, List<CityBuilder>> getFilteredCities(CityDto city);
	RequestWrapperDTO<Object, List<CityBuilder>> getAllCities(Integer page, Integer size);
	RequestWrapperDTO<CityDto, CityBuilder> updateCity(CityDto city);
	RequestWrapperDTO<String, Object> deleteCity(String code);

	RequestWrapperDTO<String, CityBuilder> getCityByName(String name);

}
