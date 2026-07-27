package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_countries")
public class CountryEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "country_sequence")
	@GenericGenerator(name = "country_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
			@Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
			@Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "COU"),
			@Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d") })
	@Column(name = "country_id")
	private String countryId;
	@Column(name = "name", unique= true)
	private String name;
	@Column(name = "iso3")
	private String iso3;
	@Column(name = "numeric_code")
	private String numericCode;
	@Column(name = "iso2")
	private String iso2;
	@Column(name = "phone_code")
	private String phoneCode;
	@Column(name = "capital")
	private String capital;
	@Column(name = "region")
	private String region;
	@Column(name = "subregion")
	private String subregion;
	@Column(name = "latitude", precision=20, scale=8)
	private BigDecimal latitude;
	@Column(name = "longitude", precision=20, scale=8)
	private BigDecimal longitude;
	@Column(name = "flags")
	private String flags;
	@Column(name = "created_at", updatable = false)
	private LocalDateTime createdAt;
	@Column(name = "updated_at")
	private LocalDateTime updatedAt;
	@Column(name = "status", columnDefinition = "boolean default true")
	private Boolean status;
/*	@OneToMany(mappedBy = "country", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	private List<CityEntity> cities;*/

	@OneToMany(mappedBy = "country", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	private List<StateEntity> states;

	@ManyToOne(fetch = FetchType.LAZY)
  	@JoinColumn(name = "currency_id")
  	private CurrencyEntity currency; 
	
	@Column(name = "isDelieverable")
	private Boolean isDelieverable;
	
	//@OneToMany(mappedBy = "country", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	@OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "country_id")
    private List<DelieveryStateEntity> delieveryState = new ArrayList<>();
	
	

  @PrePersist
  void preInsert() {
		if (null == this.status) {
			this.status = Boolean.TRUE;
		}
	  if (null == this.createdAt) {
		  ZoneId gulfZone = ZoneId.of("Asia/Dubai");
		  this.createdAt = LocalDateTime.now(gulfZone);
	  }
	  if (null == this.updatedAt) {
		  ZoneId gulfZone = ZoneId.of("Asia/Dubai");
		  this.updatedAt = LocalDateTime.now(gulfZone);
	  }
  }
}