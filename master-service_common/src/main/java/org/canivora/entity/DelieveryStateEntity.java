package org.canivora.entity;
import javax.persistence.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Parameter;
import org.canivora.utils.CustomSequenceGenerator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "tbl_delievery_states")
public class DelieveryStateEntity {

	
	@Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "delieveryState_sequence")
    @GenericGenerator(name = "delieveryState_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
            @Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
            @Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "DSTE"),
            @Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
	@JsonIgnore
    @Column(name = "delievery_State_id")
    private String delieveryStateId;
	
	@JsonProperty("stateName")
	@Column(name = "stateName")
	private String stateName;

	@JsonProperty("stateCode")
	@Column(name = "stateCode")
	private String stateCode;
	
	@JsonProperty("vendorId")
	@Column(name = "vendorId")
	private String vendorId;
	
	@JsonProperty("vendorName")
	@Column(name = "vendorName")
	private String vendorName;
	
	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "country_id", insertable = false, updatable = false)
	private CountryEntity country;

    
}
