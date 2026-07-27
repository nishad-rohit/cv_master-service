package org.canivora.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Builder
@ToString
public class CurrencyBuilder {
    private String currencyId;
    private String name;
    private String code;
    private Integer decimal;
    private String symbol;
    private BigDecimal rate;
    private Boolean active;
    private int page;
    private int size;
}

