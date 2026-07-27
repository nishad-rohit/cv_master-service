package org.canivora.service;

import org.canivora.dto.PaymentConfigDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.PaymentType;

public interface PaymentConfigService {
    RequestWrapperDTO<PaymentConfigDto, PaymentConfigDto> savePayConfigDetails(PaymentConfigDto paymentConfigDto);
    RequestWrapperDTO<PaymentType, PaymentConfigDto> getConfigDetailsByType(PaymentType type);
    RequestWrapperDTO<PaymentConfigDto, PaymentConfigDto> updatePayConfigDetails(PaymentConfigDto paymentConfigDto);

}
