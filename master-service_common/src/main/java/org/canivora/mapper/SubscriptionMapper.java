package org.canivora.mapper;

import org.canivora.dto.SubscriptionDto;
import org.canivora.entity.SubscriptionEntity;
import org.canivora.enums.Status;
import org.canivora.utils.CommonUtil;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;

public class SubscriptionMapper {
    public static SubscriptionEntity mapToEntity(SubscriptionDto subscriptionDto){
        SubscriptionEntity subscriptionEntity=new SubscriptionEntity();
        subscriptionEntity.setDescription(subscriptionDto.getDescription());
        subscriptionEntity.setTitle(subscriptionDto.getTitle());
        subscriptionEntity.setStatus(subscriptionDto.getStatus());
        subscriptionEntity.setDuration(subscriptionDto.getDuration());
        subscriptionEntity.setDurationPeriod(subscriptionDto.getDurationPeriod());
        return subscriptionEntity;
    }

    public static SubscriptionDto mapToDto(SubscriptionEntity subscriptionEntity){
        SubscriptionDto subscriptionDto=new SubscriptionDto();
        subscriptionDto.setSubscriptionId(subscriptionEntity.getSubscriptionId());
        subscriptionDto.setDescription(subscriptionEntity.getDescription());
        subscriptionDto.setTitle(subscriptionEntity.getTitle());
        subscriptionDto.setStatus(subscriptionEntity.getStatus());
        subscriptionDto.setDuration(subscriptionEntity.getDuration());
        subscriptionDto.setDurationPeriod(subscriptionEntity.getDurationPeriod());
        return subscriptionDto;
    }

    public static SubscriptionEntity mapToUpdateEntity(SubscriptionDto subscriptionDto){
        SubscriptionEntity subscriptionEntity=new SubscriptionEntity();
        subscriptionEntity.setDescription(subscriptionDto.getDescription());
        subscriptionEntity.setTitle(subscriptionDto.getTitle());
        subscriptionEntity.setStatus(subscriptionDto.getStatus());
        subscriptionEntity.setDuration(subscriptionDto.getDuration());
        subscriptionEntity.setDurationPeriod(subscriptionDto.getDurationPeriod());
        return subscriptionEntity;
    }

    public static Sort sortSubscription(SubscriptionDto subscriptionSortDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(subscriptionSortDto.getSubscriptionId())) {
            if (subscriptionSortDto.getSubscriptionId().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (subscriptionSortDto.getSubscriptionId().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(subscriptionSortDto.getStatus())){
            if (subscriptionSortDto.getStatus().equals(Status.ACTIVE)) {
                orders.add(Sort.Order.asc("status"));
            }
            if (subscriptionSortDto.getStatus().equals(Status.INACTIVE)) {
                orders.add(Sort.Order.desc("status"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(subscriptionSortDto.getTitle())) {
            if (subscriptionSortDto.getTitle().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("title").ignoreCase());
            }
            if (subscriptionSortDto.getTitle().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("title").ignoreCase());
            }
        }

        if (!CommonUtil.isNullOrEmpty(subscriptionSortDto.getDescription())) {
            if (subscriptionSortDto.getDescription().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("description").ignoreCase());
            }
            if (subscriptionSortDto.getDescription().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("description").ignoreCase());
            }
        }
        if (!CommonUtil.isNullOrEmpty(subscriptionSortDto.getDuration())) {
            if (subscriptionSortDto.getDuration().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("duration").ignoreCase());
            }
            if (subscriptionSortDto.getDuration().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("duration").ignoreCase());
            }
        }
        if (!CommonUtil.isNullOrEmpty(subscriptionSortDto.getDurationPeriod())) {
            if (subscriptionSortDto.getDurationPeriod().equalsIgnoreCase("ASC")) {
                orders.add(Sort.Order.asc("description").ignoreCase());
            }
            if (subscriptionSortDto.getDurationPeriod().equalsIgnoreCase("DESC")) {
                orders.add(Sort.Order.desc("description").ignoreCase());
            }
        }
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
