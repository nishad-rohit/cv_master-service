package org.canivora.builder;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CityBuilder {
	private String cityId;
	private String name;
	private String country;
	private String code;
	private String countryId;
	private String countryCode;
	private String flatType;
	private boolean active;
	private String state;
}