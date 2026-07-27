package org.canivora.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.Status;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminConfigDesignDto {
    private String adminDesignId;
    private String favicon;
    private String logo;
    private String loginLogo;
     private Status status;
    private Integer minimumOrder;
    private Integer maxOrder;
    private Integer invoiceNumber;
    private String invoiceRemainder;
    private Boolean allowBackOrder;
    private Boolean taxPriceInclusive;
    private String calculationBasedOn;
    private String productPriceBasedOn;
    private String shippingPriceBasedOn;
}
