package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CurrencyExchangeDto {
    private String currencyExchangeId;
    private BigDecimal rate;
    private String targetCurrency;
    private String sourceCurrency;
    // sort
    private int page;
    private int size;
}
