package org.canivora.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.entity.DelieveryStateEntity;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class Country {
	private String countryId;
	private String countryName;
	private String iso3;
	private String numericCode;
	private String iso2;
	private String phoneCode;
	private String capital;
	private String currencyId;
	private String currencyName;
	private String currencySymbol;
	private String currencyCode;
	private Integer currencyDecimal;
	private String region;
	private String subregion;
	private BigDecimal latitude;
	private BigDecimal longitude;
	private String flags;
	private boolean active = Boolean.TRUE;
	private boolean isDeliverable;
	private String vendorId;
	private List<DelieveryStateEntity> delieveryState;
	private String countryIsoCode;
	private String vendorName;
}