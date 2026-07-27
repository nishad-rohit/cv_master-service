package org.canivora.service;


import org.springframework.validation.annotation.Validated;
import org.canivora.builder.CountryBuilder;
import org.canivora.dto.CityDto;
import org.canivora.dto.Country;
import org.canivora.dto.CountryDeliveryResponseDTO;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.StateDto;

import java.util.List;
@Validated
public interface CountryService {
	RequestWrapperDTO<Country, CountryBuilder> addCountry(Country country);
	RequestWrapperDTO<List<Country>, List<CountryBuilder>> addCountries(List<Country> countries);
	RequestWrapperDTO<String, CountryBuilder> getCountryById(String code);
	RequestWrapperDTO<Object, List<CountryBuilder>> getFilteredCountries(Country country);
	RequestWrapperDTO<Object, List<CountryBuilder>> getAllCountries();
	RequestWrapperDTO<Country, CountryBuilder> updateCountry(Country country);
	RequestWrapperDTO<String, Object> deleteCountry(String code);

	RequestWrapperDTO<String, List<StateDto>> getStateByCountryId(String countryId);

	RequestWrapperDTO<String, List<CityDto>> getCityByStateId(String stateId);
	RequestWrapperDTO<Object, List<CountryDeliveryResponseDTO>> getCountryIsDelieverable();
	RequestWrapperDTO<Country, CountryDeliveryResponseDTO> addDelieverableStates(Country country);

}