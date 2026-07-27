package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChannelDto {
    private String channelId;
    private String name;
    private String code;
    private String timezone;
    private String theme;
    private String hostname;
    private String description;
    private String logo;
    private String favicon;
    private String rootCategoryId;
    private String homePageContent;
    private String homePageContent2;
    private String footerContent;
    private String homeSeo;
    private List<Currency> baseCurrencyId=new ArrayList<>();
    private List<LocaleDto> locale=new ArrayList<>();
    private List<String> inventorySourceId=new ArrayList<>();
    private String defaultLocale;
    private String baseCurrency;
    private String defaultLocaleImage;
    private int page;
    private int size;
    private String mobileHomePageContent;
    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;
  }
