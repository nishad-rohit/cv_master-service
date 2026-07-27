package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaxRateDto {
    private String taxRateId;
     private String identifier;
    private BigDecimal taxRate;
    private Boolean isZip;
    private Boolean enableZipRange;
    private String zipCode;
    private String zipFrom;
    private String zipTo;
    private String state;
    private String country;
    private int page;
    private int size;
}
