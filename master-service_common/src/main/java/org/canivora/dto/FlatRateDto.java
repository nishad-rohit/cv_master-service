package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.FlatRateType;
import org.canivora.enums.Status;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FlatRateDto {
    private String flatId;
    private BigDecimal Rate;
    private FlatRateType flatType;
    private String title;
    private String description;
    private String locale;
    private String channel;
    private Status status;
    private String country;
    private String countryId;
    private List<String> city;
    private List<StateDto> states;
    private String stateId;
    private String state;
    private Boolean allCities;
    private Integer page;
    private Integer size;
    private BigDecimal rateFrom;
    private BigDecimal rateTo;
}