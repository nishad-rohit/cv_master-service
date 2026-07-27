package org.canivora.mapper;

import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.CountryBuilder;
import org.canivora.dto.Country;
import org.canivora.dto.CountryDeliveryResponseDTO;
import org.canivora.entity.CountryEntity;
import org.canivora.entity.CurrencyEntity;
import org.canivora.entity.DelieveryStateEntity;
import org.canivora.utils.CommonUtil;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
@Component
public class CountryMapper {
	private CountryMapper() {
	}
	
	public static CountryBuilder mapToCountryBuilder(CountryEntity entity) {
		return CountryBuilder.builder().countryId(entity.getCountryId()).name(entity.getName())
				.iso3(StringUtils.isNoneBlank(entity.getIso3()) ? entity.getIso3() : StringUtils.EMPTY)
				.numericCode(entity.getNumericCode()).iso2(entity.getIso2()).phoneCode(entity.getPhoneCode())
				.capital(entity.getCapital())
				.region(entity.getRegion()).subregion(entity.getSubregion())
				.latitude(entity.getLatitude()).longitude(entity.getLongitude()).flags(entity.getFlags())
				.deliveryState(ObjectUtils.isNotEmpty(entity.getDelieveryState())? entity.getDelieveryState() : null)
				.isDelieverable(entity.getIsDelieverable())
				.active(ObjectUtils.isNotEmpty(entity.getStatus()) ? entity.getStatus() : null).build();
	}

	public static CountryEntity mapToCountryEntity(Country dto) {
		CountryEntity entity = new CountryEntity();
		entity.setCountryId(dto.getCountryId());
		entity.setName(dto.getCountryName());
		entity.setIso3(dto.getIso3());
		entity.setNumericCode(dto.getNumericCode());
		entity.setIso2(dto.getIso2());
		entity.setPhoneCode(dto.getPhoneCode());
		entity.setCapital(dto.getCapital());
		if (!CommonUtil.isNullOrEmpty(dto.getCurrencyId())) {
			CurrencyEntity currencyEntity = new CurrencyEntity();
			currencyEntity.setCurrencyId(dto.getCurrencyId());
 		}
		entity.setRegion(dto.getRegion());
		entity.setSubregion(dto.getSubregion());
		entity.setLatitude(dto.getLatitude());
		entity.setLongitude(dto.getLongitude());
		entity.setFlags(dto.getFlags());
		entity.setStatus(dto.isActive());
		entity.setIsDelieverable(dto.isDeliverable());
		return entity;
	}

	public static List<CountryEntity> mapToCountryEntity(List<Country> dtos) {
		return dtos.stream().map(CountryMapper::mapToCountryEntity).collect(Collectors.toList());
	}

	public static CountryEntity compareToUpdateCountry(Country country, CountryEntity countryEntity) {
		if (StringUtils.isNotBlank(country.getCapital()) && !country.getCapital().equals(countryEntity.getCapital())) {
			countryEntity.setCapital(country.getCapital());
		}
		if (StringUtils.isNotBlank(country.getCurrencyId())) {
			CurrencyEntity currencyEntity = new CurrencyEntity();
			currencyEntity.setCurrencyId(country.getCurrencyId());
			countryEntity.setCurrency(currencyEntity);
		}
			if (StringUtils.isNotBlank(country.getFlags()) && !country.getFlags().equals(countryEntity.getFlags())) {
				countryEntity.setFlags(country.getFlags());
			}
			if (StringUtils.isNotBlank(country.getIso2()) && !country.getIso2().equals(countryEntity.getIso2())) {
				countryEntity.setIso2(country.getIso2());
			}
			if (StringUtils.isNotBlank(country.getIso3()) && !country.getIso3().equals(countryEntity.getIso3())) {
				countryEntity.setIso3(country.getIso3());
			}
			if (StringUtils.isNotBlank(country.getCountryName()) && !country.getCountryName().equals(countryEntity.getName())) {
				countryEntity.setName(country.getCountryName());
			}
			if (StringUtils.isNotBlank(country.getNumericCode()) && !country.getNumericCode().equals(countryEntity.getNumericCode())) {
				countryEntity.setNumericCode(country.getNumericCode());
			}
			if (StringUtils.isNotBlank(country.getPhoneCode())
					&& !country.getPhoneCode().equals(countryEntity.getPhoneCode())) {
				countryEntity.setPhoneCode(country.getPhoneCode());
			}
			if (StringUtils.isNotBlank(country.getRegion()) && !country.getRegion().equals(countryEntity.getRegion())) {
				countryEntity.setRegion(country.getRegion());
			}
			if (StringUtils.isNotBlank(country.getSubregion()) && !country.getSubregion().equals(countryEntity.getSubregion())) {
				countryEntity.setSubregion(country.getSubregion());
			}
			if (null != country.getLatitude() && country.getLatitude().compareTo(countryEntity.getLatitude()) != 0) {
				countryEntity.setLatitude(country.getLatitude());
			}
			if (null != country.getLongitude() && country.getLongitude().compareTo(countryEntity.getLongitude()) != 0) {
				countryEntity.setLongitude(country.getLongitude());
			}
			
			if (!CommonUtil.isNullOrEmpty(country.getDelieveryState())) {
				for (DelieveryStateEntity state:country.getDelieveryState())
				{
					state.setVendorId(country.getVendorId());
					state.setVendorName(country.getVendorName());
				}
				countryEntity.setDelieveryState(country.getDelieveryState());
			}
			countryEntity.setIsDelieverable(country.isDeliverable());
			Date in = new Date();
			LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
			countryEntity.setUpdatedAt(createdAt);
			return countryEntity;
		
    }
	
	public static CountryDeliveryResponseDTO mapToCountryDeliveryResponseDTO(CountryEntity entity) {
		CountryDeliveryResponseDTO response = new CountryDeliveryResponseDTO();
		response.setDelieveryState(entity.getDelieveryState());
		response.setCountryIsoCode(entity.getIso2());
		response.setCountryName(entity.getName());
		response.setDeliverable(entity.getIsDelieverable());
		response.setCountryId(entity.getCountryId());
		return response;
	}

}