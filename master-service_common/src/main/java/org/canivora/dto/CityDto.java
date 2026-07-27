package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.entity.StateEntity;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CityDto {
	private String cityId;
	private String name;
	private String countryName;
	private String code;
	private String countryId;
	private String countryCode;
	private List<String> countryIds;
	private List<String> codes;
	private boolean active = Boolean.TRUE;
	private String stateId;
	@JsonIgnore
	private StateEntity state;
}