package org.canivora.dto;

import lombok.Data;
import org.canivora.enums.PaymentType;

@Data
public class PaymentConfigDto {
    private String paymentConfigId;
    private String privateKey;
    private String secretKey;
    private Boolean status;
    private PaymentType paymentType;
}
