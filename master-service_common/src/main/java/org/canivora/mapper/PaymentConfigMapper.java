package org.canivora.mapper;

import org.canivora.dto.PaymentConfigDto;
import org.canivora.entity.PaymentConfigEntity;

public class PaymentConfigMapper {

    public static PaymentConfigEntity mapToEntity(PaymentConfigDto paymentConfig){
        PaymentConfigEntity paymentConfigEntity = new PaymentConfigEntity();
        paymentConfigEntity.setPaymentType(paymentConfig.getPaymentType());
        paymentConfigEntity.setPrivateKey(paymentConfig.getPrivateKey());
        paymentConfigEntity.setSecretKey(paymentConfig.getSecretKey());
        return paymentConfigEntity;
    }

    public static PaymentConfigDto mapToConfigDto(PaymentConfigEntity paymentConfig){
        PaymentConfigDto paymentConfigDto = new PaymentConfigDto();
        paymentConfigDto.setPaymentConfigId(paymentConfig.getPaymentConfigId());
        paymentConfigDto.setPaymentType(paymentConfig.getPaymentType());
        paymentConfigDto.setPrivateKey(paymentConfig.getPrivateKey());
        paymentConfigDto.setSecretKey(paymentConfig.getSecretKey());
        paymentConfigDto.setStatus(paymentConfig.getStatus());
        return paymentConfigDto;
    }
    public static PaymentConfigEntity updateToEntity(PaymentConfigDto paymentConfig, PaymentConfigEntity paymentConfigEntity){
         paymentConfigEntity.setPaymentType(paymentConfig.getPaymentType());
        paymentConfigEntity.setPrivateKey(paymentConfig.getPrivateKey());
        paymentConfigEntity.setSecretKey(paymentConfig.getSecretKey());
        paymentConfigEntity.setStatus(paymentConfig.getStatus());
        return paymentConfigEntity;
    }

}
