package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Currency {
    private String currencyId;
    private String name;
    private String code;
    private Integer decimal;
    private String symbol;
  //  private BigDecimal rate;
    private boolean active = Boolean.TRUE;
    //Filters
    private String countryCode;
    private String countryName;
 }
