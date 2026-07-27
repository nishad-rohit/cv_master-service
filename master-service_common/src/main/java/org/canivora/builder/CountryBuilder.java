package org.canivora.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.List;

import org.canivora.entity.DelieveryStateEntity;

@Getter
@Builder
@ToString
public class CountryBuilder {
	private String countryId;
	private String name;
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
	private boolean active;
	private String vendorId;
	private List<DelieveryStateEntity> deliveryState;
	private Boolean isDelieverable;
	private String vendorName;
}