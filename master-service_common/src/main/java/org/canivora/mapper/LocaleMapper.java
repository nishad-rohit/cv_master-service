package org.canivora.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.canivora.dto.LocaleDto;
import org.canivora.entity.LocaleEntity;
import org.canivora.enums.LocaleDirection;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LocaleMapper {

    public static LocaleEntity mapToLocaleEntity(LocaleDto dto) {
      LocaleEntity entity=new LocaleEntity();

        if (!CommonUtil.isNullOrEmpty(dto.getCode())) {
            entity.setCode(dto.getCode());
        }
        if (!CommonUtil.isNullOrEmpty(dto.getName())) {
            entity.setName(dto.getName());
        }
        if (!CommonUtil.isNullOrEmpty(dto.getDirection())) {
            if (dto.getDirection().equals(LocaleDirection.RTL)){
                entity.setDirection(LocaleDirection.RTL);
            }
            if (dto.getDirection().equals(LocaleDirection.LTR)) {
                entity.setDirection(LocaleDirection.LTR);
            }
        }
        if (!CommonUtil.isNullOrEmpty(dto.getLocaleImage())) {
            entity.setLocaleImage(dto.getLocaleImage());
        }
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        entity.setCreatedAt(createdAt);
        entity.setUpdatedAt(createdAt);
         return entity;
    }
    public static LocaleDto mapToLocaleDto(LocaleEntity localeEntity) {
        LocaleDto localeDto=new LocaleDto();
        localeDto.setLocaleId(localeEntity.getLocaleId());
        localeDto.setCode(localeEntity.getCode());
        localeDto.setLocaleImage(localeEntity.getLocaleImage());
        localeDto.setName(localeEntity.getName());
        localeDto.setDirection(localeEntity.getDirection());
         return localeDto;
    }

    public static Sort createSort(LocaleDto localeDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(localeDto.getLocaleId())){
            if (localeDto.getLocaleId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (localeDto.getLocaleId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(localeDto.getDirection())){
            if (localeDto.getDirection().equals(LocaleDirection.LTR)){
                orders.add(Sort.Order.asc("direction"));
            }
            if (localeDto.getDirection().equals(LocaleDirection.RTL)){
                orders.add(Sort.Order.desc("direction"));
            }
        }
         Utils.addSortOrder(orders, "code", localeDto.getCode());
        Utils.addSortOrder(orders, "name", localeDto.getName());
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
