package org.canivora.serviceImpl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.PaymentConfigDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.entity.PaymentConfigEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.enums.PaymentType;
import org.canivora.exception.CustomGlobalException;
import org.canivora.mapper.PaymentConfigMapper;
import org.canivora.repository.PaymentConfigRepository;
import org.canivora.service.PaymentConfigService;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentConfigServiceImpl implements PaymentConfigService {

    private final PaymentConfigRepository paymentConfigRepository;

    @Override
    public RequestWrapperDTO<PaymentConfigDto, PaymentConfigDto> savePayConfigDetails(PaymentConfigDto paymentConfigDto) {
        try{

        if (CommonUtil.isNullOrEmpty(paymentConfigDto.getSecretKey()) || CommonUtil.isNullOrEmpty(paymentConfigDto.getPrivateKey())
                && CommonUtil.isNullOrEmpty(paymentConfigDto.getPaymentType())){
            throw new CustomGlobalException(String.format(Error.ERROR_INVALID_REQ.getDescription(), Domain.PAYMENT_TYPE.getDescription()),
                    Error.ERROR_INVALID_REQ.getCode());
        }

         PaymentConfigEntity paymentConfigEntity = paymentConfigRepository.save(PaymentConfigMapper.mapToEntity(paymentConfigDto));
            if (CommonUtil.isNullOrEmpty(paymentConfigEntity)){
                throw new CustomGlobalException(String.format(Error.ERROR_INVALID_REQ.getDescription(), Domain.PAYMENT_TYPE.getDescription()),
                        Error.ERROR_INVALID_REQ.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.PAYMENT_TYPE.getDescription(),
                    PaymentConfigMapper.mapToConfigDto(paymentConfigEntity),
                    Domain.PAYMENT_TYPE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }catch (CustomGlobalException e){
            throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.CHANNEL.getDescription()),
                    Error.ERROR_CREATE.getCode());
        }
    }

    @Override
   public RequestWrapperDTO<PaymentType, PaymentConfigDto> getConfigDetailsByType(PaymentType type){
        try{
            List<PaymentConfigEntity> paymentConfigEntityList = paymentConfigRepository.findByPaymentTypeAndStatus(type, Boolean.TRUE);
            if (CommonUtil.isNullOrEmpty(paymentConfigEntityList)){
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.PAYMENT_TYPE.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            PaymentConfigEntity paymentConfigEntity = paymentConfigEntityList.stream()
                    .filter(paymentConfigEntity1 -> paymentConfigEntity1.getPaymentType().equals(type)).findFirst().get();
            if (CommonUtil.isNullOrEmpty(paymentConfigEntity)){
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.PAYMENT_TYPE.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.PAYMENT_TYPE.getDescription(),
                    PaymentConfigMapper.mapToConfigDto(paymentConfigEntity),
                    Domain.PAYMENT_TYPE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }catch (CustomGlobalException e){
            throw new CustomGlobalException(e.getCode(), e.getMessage());
        }
        }

    @Override
    public RequestWrapperDTO<PaymentConfigDto, PaymentConfigDto> updatePayConfigDetails(PaymentConfigDto paymentConfigDto) {
        try{

            if (CommonUtil.isNullOrEmpty(paymentConfigDto.getSecretKey()) || CommonUtil.isNullOrEmpty(paymentConfigDto.getPrivateKey())
             && CommonUtil.isNullOrEmpty(paymentConfigDto.getPaymentType())){
                throw new CustomGlobalException(String.format(Error.ERROR_INVALID_REQ.getDescription(), Domain.PAYMENT_TYPE.getDescription()),
                        Error.ERROR_INVALID_REQ.getCode());
            }
            List<PaymentConfigEntity> paymentConfigEntityList = paymentConfigRepository
                    .findByPaymentTypeAndStatus(paymentConfigDto.getPaymentType(), Boolean.TRUE);
            if (CommonUtil.isNullOrEmpty(paymentConfigEntityList)){
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.PAYMENT_TYPE.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            PaymentConfigEntity paymentConfigEntity = paymentConfigEntityList.stream()
                    .filter(paymentConfigEntity1 -> paymentConfigEntity1.getPaymentType()
                            .equals(paymentConfigDto.getPaymentType())).findFirst().get();
            if (CommonUtil.isNullOrEmpty(paymentConfigEntity)){
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.PAYMENT_TYPE.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            PaymentConfigEntity updatedPaymentConfig = paymentConfigRepository
                    .save(PaymentConfigMapper.updateToEntity(paymentConfigDto, paymentConfigEntity));

            if (CommonUtil.isNullOrEmpty(updatedPaymentConfig)){
                throw new CustomGlobalException(String.format(Error.ERROR_INVALID_REQ.getDescription(), Domain.PAYMENT_TYPE.getDescription()),
                        Error.ERROR_INVALID_REQ.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.PAYMENT_TYPE.getDescription(),
                    PaymentConfigMapper.mapToConfigDto(updatedPaymentConfig),
                    Domain.PAYMENT_TYPE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }catch (CustomGlobalException e){
            throw new CustomGlobalException(e.getCode(), e.getMessage());
        }
    }
}
