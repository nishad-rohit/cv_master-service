package org.canivora.service;

import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.SubscriptionDto;

import java.util.List;

public interface SubscriptionService {
    RequestWrapperDTO<SubscriptionDto, SubscriptionDto> addSubscription(SubscriptionDto subscriptionDto);
    RequestWrapperDTO<Object, List<SubscriptionDto>> getAllSubscription(Integer page, Integer size, SubscriptionDto subscriptionSortDto);
    RequestWrapperDTO<SubscriptionDto, SubscriptionDto> updateSubscription(SubscriptionDto subscriptionDto);
    RequestWrapperDTO<String, Object> deleteSubscriptionById(String menuId);
    RequestWrapperDTO<String, SubscriptionDto> findBySubscriptionId(String menuId);
}
