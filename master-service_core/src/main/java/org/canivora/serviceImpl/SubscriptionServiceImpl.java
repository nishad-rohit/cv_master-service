package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.SubscriptionDto;
import org.canivora.entity.SubscriptionEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.SubscriptionMapper;
import org.canivora.repository.SubscriptionRepository;
import org.canivora.service.SubscriptionService;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;


    @Override
    public RequestWrapperDTO<SubscriptionDto, SubscriptionDto> addSubscription(SubscriptionDto subscriptionDto) {
        try {
            if (isSubscriptionInvalidToCreate(subscriptionDto)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), "Subscription"), Error.ERROR_CREATE.getCode());
            }
            SubscriptionEntity subscriptionEntity=subscriptionRepository.save(SubscriptionMapper.mapToEntity(subscriptionDto));
            if (CommonUtil.isNullOrEmpty(subscriptionEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(subscriptionDto, Domain.SUBSCRIPTION.getDescription(),
                    SubscriptionMapper.mapToDto(subscriptionEntity), Domain.SUBSCRIPTION.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.ADDED_SUBSCRIPTION_SUCCESS_MSG));
        }catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }


    @Override
    public RequestWrapperDTO<Object, List<SubscriptionDto>> getAllSubscription(Integer page, Integer size, SubscriptionDto subscriptionSortDto) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<SubscriptionEntity> subscriptionEntities = subscriptionRepository.findAll(
                    Utils.getPageRequest(page, size, SubscriptionMapper.sortSubscription(subscriptionSortDto)));
            if (subscriptionEntities.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(subscriptionEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.SUBSCRIPTION.getDescription(),
                    subscriptionEntities.stream().map(SubscriptionMapper::mapToDto).collect(Collectors.toList()),
                    Domain.SUBSCRIPTION.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<SubscriptionDto, SubscriptionDto> updateSubscription(SubscriptionDto subscriptionDto) {
        try {
            if (CommonUtil.isNullOrEmpty(subscriptionDto.getSubscriptionId())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            SubscriptionEntity subscriptionEntities = subscriptionRepository.findById(subscriptionDto.getSubscriptionId())
                    .orElseThrow(NoRecordsFoundException::new);
            if (CommonUtil.isNullOrEmpty(subscriptionEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            SubscriptionEntity subscriptionEntity=subscriptionRepository.save(SubscriptionMapper.mapToUpdateEntity(subscriptionDto));
            if (CommonUtil.isNullOrEmpty(subscriptionEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(subscriptionDto, Domain.SUBSCRIPTION.getDescription(),
                    SubscriptionMapper.mapToDto(subscriptionEntity), Domain.SUBSCRIPTION.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.UPDATED_SUBSCRIPTION_SUCCESS_MSG));
        }catch (RecordNotFoundException e){
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }catch (Exception ex) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteSubscriptionById(String subscriptionId) {
        try {
            SubscriptionEntity subscriptionEntities = subscriptionRepository.findById(subscriptionId).orElseThrow(NoRecordsFoundException::new);
            if (CommonUtil.isNullOrEmpty(subscriptionEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            subscriptionRepository.deleteById(subscriptionId);
            return CommonRequestWrapperUtil.buildRequestWrapper(subscriptionId, Domain.SUBSCRIPTION.getDescription(),
                   null, Domain.SUBSCRIPTION.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.DELETED_SUBSCRIPTION_SUCCESS_MSG));
        } catch (RecordNotFoundException e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, SubscriptionDto> findBySubscriptionId(String subscriptionId) {
        try {
            SubscriptionEntity subscriptionEntities = subscriptionRepository.findById(subscriptionId).orElseThrow(NoRecordsFoundException::new);
            if (CommonUtil.isNullOrEmpty(subscriptionEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(subscriptionId, Domain.SUBSCRIPTION.getDescription(),
                     SubscriptionMapper.mapToDto(subscriptionEntities), Domain.SUBSCRIPTION.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    private boolean isSubscriptionInvalidToCreate(SubscriptionDto subscriptionDto) {
        return subscriptionDto == null || CommonUtil.isNullOrEmpty(subscriptionDto.getTitle())
                || CommonUtil.isNullOrEmpty(subscriptionDto.getDescription())
                || CommonUtil.isNullOrEmpty(subscriptionDto.getDuration()) || CommonUtil.isNullOrEmpty(subscriptionDto.getDurationPeriod());
    }

}
