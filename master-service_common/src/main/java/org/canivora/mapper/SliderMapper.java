package org.canivora.mapper;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.NoArgsConstructor;
import org.canivora.dto.SliderDto;
import org.canivora.entity.SliderEntity;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;
import org.springframework.data.domain.Sort;

@NoArgsConstructor
public class SliderMapper {
    public static SliderEntity mapToEntity(SliderDto sliderDto) {
        SliderEntity sliderEntity = new SliderEntity();
        sliderEntity.setTitle(sliderDto.getTitle());
        sliderEntity.setLocale(sliderDto.getLocale());
        Date in = new Date();
        LocalDateTime createdAt = LocalDateTime.ofInstant(in.toInstant(), ZoneId.systemDefault());
        sliderEntity.setCreatedDate(createdAt);
        sliderEntity.setUpdatedDate(createdAt);
        sliderEntity.setExpireDate(sliderDto.getExpireDate());
        sliderEntity.setContent(sliderDto.getContent());
        sliderEntity.setChannelId(sliderDto.getChannelId());
        sliderEntity.setSortOrder(sliderDto.getSortOrder());
        sliderEntity.setBackgroundColor(sliderDto.getBackgroundColor());
        sliderEntity.setUrl(sliderDto.getUrl());
        sliderEntity.setShortTitle(sliderDto.getShortTitle());
        sliderEntity.setIsWeb(Boolean.FALSE);
        if (!CommonUtil.isNullOrEmpty(sliderDto.getIsWeb())){
            sliderEntity.setIsWeb(sliderDto.getIsWeb());
        }
         return sliderEntity;
    }

    public static SliderDto mapToSliderDto(SliderEntity saveSliderEntity) {
        SliderDto dto = new SliderDto();
        dto.setSliderId(saveSliderEntity.getSliderId());
        dto.setTitle(saveSliderEntity.getTitle());
        dto.setContent(saveSliderEntity.getContent());
        dto.setLocale(saveSliderEntity.getLocale());
        dto.setChannelId(saveSliderEntity.getChannelId());
        dto.setExpireDate(saveSliderEntity.getExpireDate());
        dto.setBannerImagePath(saveSliderEntity.getBannerImagePath());
        dto.setSortOrder(saveSliderEntity.getSortOrder());
        dto.setBackgroundColor(saveSliderEntity.getBackgroundColor());
        dto.setUrl(saveSliderEntity.getUrl());
        dto.setIsWeb(Boolean.TRUE.equals(saveSliderEntity.getIsWeb()));
        dto.setShortTitle(saveSliderEntity.getShortTitle());
        return dto;
    }
    public static Sort createSort(SliderDto sliderDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(sliderDto.getSliderId())) {
            if (sliderDto.getSliderId().equals("ASC")) {
                orders.add(Sort.Order.asc("createdDate"));
            }
            if (sliderDto.getSliderId().equals("DESC")) {
                orders.add(Sort.Order.desc("createdDate"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(sliderDto.getBannerImagePath())){
            if (sliderDto.getBannerImagePath().equals("ASC")) {
                orders.add(Sort.Order.asc("expireDate"));
            }
            if (sliderDto.getBannerImagePath().equals("DESC")) {
                orders.add(Sort.Order.desc("expireDate"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(sliderDto.getShortTitle())){
            if (sliderDto.getShortTitle().equals("ASC")) {
                orders.add(Sort.Order.asc("shortTitle").ignoreCase());
            }
            if (sliderDto.getShortTitle().equals("DESC")) {
                orders.add(Sort.Order.desc("shortTitle").ignoreCase());
            }
        }
         Utils.addSortOrder(orders, "locale", sliderDto.getLocale());
        Utils.addSortOrder(orders, "channelId", sliderDto.getChannelId());
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }

    }
