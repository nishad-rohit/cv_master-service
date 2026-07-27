package org.canivora.mapper;

import lombok.RequiredArgsConstructor;
import org.canivora.dto.*;
import org.canivora.dto.Currency;
import org.canivora.entity.*;
import org.canivora.repository.CurrencyRepository;
import org.canivora.repository.InventorySourcesRepository;
import org.canivora.repository.LocaleRepository;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;
@Component
@RequiredArgsConstructor
public class ChannelMapper {
    private static LocaleRepository localeRepository;

    @Autowired
    public ChannelMapper(LocaleRepository localeRepository){
        ChannelMapper.localeRepository = localeRepository;
    }

    public static ChannelEntity mapToEntity(ChannelDto channelDto, LocaleRepository localeRepository,
                                            CurrencyRepository currencyRepository,
                                            InventorySourcesRepository inventorySourcesRepository) {
        ChannelEntity channelEntity = new ChannelEntity();
        channelEntity.setCode(channelDto.getCode());
        channelEntity.setFavicon(channelDto.getFavicon());
        channelEntity.setDescription(channelDto.getDescription());
        channelEntity.setLogo(channelDto.getLogo());
        channelEntity.setHostname(channelDto.getHostname());
        channelEntity.setTheme(channelDto.getTheme());
         channelEntity.setRootCategoryId(channelDto.getRootCategoryId());
        channelEntity.setBaseCurrencyId(channelDto.getBaseCurrency());
        channelEntity.setDefaultLocaleId(channelDto.getDefaultLocale());

        ChannelTranslationsEntity channelTranslationsEntity = getChannelTranslationsEntity(channelDto, channelEntity);
        channelEntity.setChannelTranslations(Collections.singletonList(channelTranslationsEntity));

        // Set LocaleEntity
        if (!CommonUtil.isNullOrEmpty(channelDto.getLocale())) {
            Set<LocaleEntity> localeEntities = channelDto.getLocale().stream()
                    .map(localeCode -> localeRepository.findByCodeAndIsDeleted(localeCode.getCode(), Boolean.FALSE))
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());
            channelEntity.setLocale(localeEntities);
        }

        // Set InventorySourcesEntity
        if (!CommonUtil.isNullOrEmpty(channelDto.getInventorySourceId())) {
            Set<InventorySourcesEntity> inventorySourcesEntities = channelDto.getInventorySourceId().stream()
                    .map(inventorySourceId -> inventorySourcesRepository.findById(inventorySourceId).orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            channelEntity.setInventorySources(inventorySourcesEntities);
        }

        // Set CurrencyEntity
        if (!CommonUtil.isNullOrEmpty(channelDto.getBaseCurrencyId())) {
            Set<CurrencyEntity> currencyEntities = channelDto.getBaseCurrencyId().stream()
                    .map(currencyCode -> currencyRepository.findByCode(currencyCode.getCode()))
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());

            channelEntity.setCurrency(currencyEntities);
        }
        if (!CommonUtil.isNullOrEmpty(channelDto.getMobileHomePageContent())){
         /* List<ChannelMobileHomePageContentEntity> channelMobileHomePage=  channelDto.getMobileHomePageContent().stream()
                    .map(mobileHomePage -> mapToChannelMobileHomePage(mobileHomePage, channelEntity))
                    .collect(Collectors.toList());*/
          channelEntity.setMobileHomePageContent(channelDto.getMobileHomePageContent());
        }
        return channelEntity;

    }

    private static ChannelTranslationsEntity getChannelTranslationsEntity(ChannelDto channelDto, ChannelEntity channelEntity) {
        ChannelTranslationsEntity channelTranslationsEntity = new ChannelTranslationsEntity();
        channelTranslationsEntity.setChannel(channelEntity);
        channelTranslationsEntity.setDescription(channelDto.getDescription());
        channelTranslationsEntity.setName(channelDto.getName());
        channelTranslationsEntity.setFooterContent(channelDto.getFooterContent());
        channelTranslationsEntity.setHomeSeo(channelDto.getHomeSeo());
        channelTranslationsEntity.setHomePageContent(channelDto.getHomePageContent());
        channelTranslationsEntity.setHomePageContent2(channelDto.getHomePageContent2());
        channelTranslationsEntity.setMetaDescription(channelDto.getMetaDescription());
        channelTranslationsEntity.setMetaTitle(channelDto.getMetaTitle());
        channelTranslationsEntity.setMetaKeywords(channelDto.getMetaKeywords());
        return channelTranslationsEntity;
    }

    public static ChannelDto mapToDto(ChannelEntity channelEntity) {
        ChannelDto channelDto=new ChannelDto();
         channelDto.setChannelId(channelEntity.getChannelId());
        channelDto.setCode(channelEntity.getCode());
        channelDto.setFavicon(channelEntity.getFavicon());
        channelDto.setDescription(channelEntity.getDescription());
        channelDto.setLogo(channelEntity.getLogo());
        channelDto.setHostname(channelEntity.getHostname());
        channelDto.setTheme(channelEntity.getTheme());
        channelDto.setMobileHomePageContent(channelEntity.getMobileHomePageContent());
        if (!CommonUtil.isNullOrEmpty(channelEntity.getChannelTranslations())){
            channelDto.setName(channelEntity.getChannelTranslations().get(0).getName());
            channelDto.setHomePageContent(channelEntity.getChannelTranslations().get(0).getHomePageContent());
            channelDto.setHomePageContent2(channelEntity.getChannelTranslations().get(0).getHomePageContent2());
            channelDto.setHomeSeo(channelEntity.getChannelTranslations().get(0).getHomeSeo());
            channelDto.setFooterContent(channelEntity.getChannelTranslations().get(0).getFooterContent());
            channelDto.setRootCategoryId(channelEntity.getRootCategoryId());
            channelDto.setMetaDescription(channelEntity.getChannelTranslations().get(0).getMetaDescription());
            channelDto.setMetaTitle(channelEntity.getChannelTranslations().get(0).getMetaTitle());
            channelDto.setMetaKeywords(channelEntity.getChannelTranslations().get(0).getMetaKeywords());

        }
        channelDto.setDefaultLocale(channelEntity.getDefaultLocaleId());
        channelDto.setBaseCurrency(channelEntity.getBaseCurrencyId());
      //  channelDto.setBaseCurrencyId(channelEntity.getBaseCurrencyId());
        Set<LocaleEntity> locale=channelEntity.getLocale();
        Set<InventorySourcesEntity> inventorySources=channelEntity.getInventorySources();
        Set<CurrencyEntity> currency=channelEntity.getCurrency().stream().filter(currencyEntity -> currencyEntity.getStatus()
                .equals(Boolean.TRUE)).collect(Collectors.toSet());
        channelDto.setLocale( locale.stream()
                .filter(localeEntity -> localeEntity.getIsDeleted().equals(Boolean.FALSE))
                .map(localeEntity -> {
            LocaleDto localeDto=new LocaleDto();
            localeDto.setName(localeEntity.getName());
            localeDto.setCode(localeEntity.getCode());
             String localeImage = localeEntity.getLocaleImage();
             localeDto.setLocaleImage(localeImage == null || localeImage.trim().isEmpty() ? null : localeImage);
            return localeDto;
        }).collect(Collectors.toList()));
        channelDto.setBaseCurrencyId(
                currency.stream().map(currencyEntity ->{
                    Currency currencyDto=new Currency();
                    currencyDto.setName(currencyEntity.getName());
                    currencyDto.setCode(currencyEntity.getCode());
                    currencyDto.setSymbol(currencyEntity.getSymbol());
                    return currencyDto;
                }).collect(Collectors.toList()));
        channelDto.setInventorySourceId(inventorySources.stream().map(InventorySourcesEntity::getName).collect(Collectors.toList()));

        channelDto.setBaseCurrency(channelEntity.getBaseCurrencyId());
        channelDto.setDefaultLocale(channelEntity.getDefaultLocaleId());
        if (!CommonUtil.isNullOrEmpty(channelEntity.getDefaultLocaleId())){
         LocaleEntity localeEntity= localeRepository.findByCodeAndIsDeleted(channelEntity.getDefaultLocaleId(), Boolean.FALSE).get(0);
         if (!CommonUtil.isNullOrEmpty(localeEntity)){
             channelDto.setDefaultLocaleImage(localeEntity.getLocaleImage());
         }
        }
       /* if (!CommonUtil.isNullOrEmpty(channelEntity.getChannelMobileHomePageContent())){
            channelDto.setMobileHomePageContent();
        }*/
         return channelDto;
    }


    public static ChannelEntity compareToEntity(ChannelEntity channelEntity, ChannelDto channelDto,
                                                                     LocaleRepository localeRepository,
                                                                     CurrencyRepository currencyRepository,
                                                                     InventorySourcesRepository inventorySourcesRepository) {

        channelEntity.setCode(channelDto.getCode());
        channelEntity.setFavicon(channelDto.getFavicon());
        channelEntity.setDescription(channelDto.getDescription());
        channelEntity.setLogo(channelDto.getLogo());
        channelEntity.setHostname(channelDto.getHostname());
        channelEntity.setTheme(channelDto.getTheme());
        channelEntity.setDefaultLocaleId(channelDto.getChannelId());
        channelEntity.setMobileHomePageContent(channelDto.getMobileHomePageContent());
        channelEntity.setBaseCurrencyId(channelDto.getBaseCurrency());
        channelEntity.setDefaultLocaleId(channelDto.getDefaultLocale());
        List<ChannelTranslationsEntity> channelTranslationList = channelEntity.getChannelTranslations();
        if (CommonUtil.isNullOrEmpty(channelTranslationList)){
            return channelEntity;
        }
        ChannelTranslationsEntity channelTranslationsEntity = getChannelTranslationsEntity(channelEntity,
                channelDto, channelTranslationList);
        channelTranslationList.add(channelTranslationsEntity);
        // Set LocaleEntity
        if (!CommonUtil.isNullOrEmpty(channelDto.getLocale())) {
            Set<LocaleEntity> localeEntities = channelDto.getLocale().stream()
                    .map(localeCode -> localeRepository.findByCodeAndIsDeleted(localeCode.getCode(), Boolean.FALSE))
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());
            channelEntity.setLocale(localeEntities);
        }

        // Set InventorySourcesEntity
        if (!CommonUtil.isNullOrEmpty(channelDto.getInventorySourceId())) {
            Set<InventorySourcesEntity> inventorySourcesEntities = channelDto.getInventorySourceId().stream()
                    .map(inventorySourceId -> inventorySourcesRepository.findById(inventorySourceId).orElse(null))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            channelEntity.setInventorySources(inventorySourcesEntities);
        }

        // Set CurrencyEntity
        if (!CommonUtil.isNullOrEmpty(channelDto.getBaseCurrencyId())) {
            Set<CurrencyEntity> currencyEntities = channelDto.getBaseCurrencyId().stream()
                    .map(currencyCode -> currencyRepository.findByCode(currencyCode.getCode()))
                    .filter(Objects::nonNull)
                    .flatMap(List::stream)
                    .collect(Collectors.toSet());

            channelEntity.setCurrency(currencyEntities);
        }
        return channelEntity;
    }

    private static ChannelTranslationsEntity getChannelTranslationsEntity(ChannelEntity channelEntity, ChannelDto channelDto,
                                                                           List<ChannelTranslationsEntity> channelTranslationList) {
        ChannelTranslationsEntity channelTranslationsEntity = channelTranslationList.get(0);
        channelTranslationsEntity.setChannel(channelEntity);
        channelTranslationsEntity.setDescription(channelDto.getDescription());
        //   channelTranslationsEntity.setLocale(channelDto.getLocale());
        channelTranslationsEntity.setName(channelDto.getName());
        channelTranslationsEntity.setFooterContent(channelDto.getFooterContent());
        channelTranslationsEntity.setHomeSeo(channelDto.getHomeSeo());
        channelTranslationsEntity.setHomePageContent(channelDto.getHomePageContent());
        channelTranslationsEntity.setHomePageContent2(channelDto.getHomePageContent2());
        channelTranslationsEntity.setMetaDescription(channelDto.getMetaDescription());
        channelTranslationsEntity.setMetaTitle(channelDto.getMetaTitle());
        channelTranslationsEntity.setMetaKeywords(channelDto.getMetaKeywords());

        return channelTranslationsEntity;
    }

    public static Sort createSort(ChannelDto channelDto) {
        List<Sort.Order> orders = new ArrayList<>();
         if (!CommonUtil.isNullOrEmpty(channelDto.getChannelId())){
            if (channelDto.getChannelId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (channelDto.getChannelId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(channelDto.getName())) {
            if (channelDto.getName().equals("ASC")) {
                orders.add(Sort.Order.asc("channelTranslations.name"));
            } else if (channelDto.getName().equals("DESC")) {
                orders.add(Sort.Order.desc("channelTranslations.name"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(channelDto.getName())) {
            if (channelDto.getName().equals("ASC")) {
                orders.add(Sort.Order.asc("code").ignoreCase());
            } else if (channelDto.getName().equals("DESC")) {
                orders.add(Sort.Order.desc("code").ignoreCase());
            }
        }
        Utils.addSortOrder(orders, "code", channelDto.getCode());
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
