package org.canivora.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SourceCurrencyDto {
    private String currencySourceId;
    private String sourceCurrency;
    private String currencyId;
    private String countryId;
}
