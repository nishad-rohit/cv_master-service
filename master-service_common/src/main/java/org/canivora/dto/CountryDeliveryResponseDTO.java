package org.canivora.dto;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.entity.DelieveryStateEntity;

@Getter
@Setter
@NoArgsConstructor
public class CountryDeliveryResponseDTO {
	
	private String countryName;
	private boolean isDeliverable;
	private String vendorId;
	private List<DelieveryStateEntity> delieveryState;
	private String countryIsoCode;
	private String vendorName;
	private String countryId;

}
