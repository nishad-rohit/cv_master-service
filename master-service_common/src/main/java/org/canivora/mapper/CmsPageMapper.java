package org.canivora.mapper;

import org.springframework.data.domain.Sort;
import org.canivora.dto.CmsPageDto;
import org.canivora.entity.CmsPageTranslationEntity;
import org.canivora.entity.CmsPagesEntity;
import org.canivora.entity.LocaleEntity;
import org.canivora.utils.CommonUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CmsPageMapper {
    public static CmsPagesEntity mapToEntity(CmsPageDto cmsPageDto, List<LocaleEntity> localeDto) {
        CmsPagesEntity cmsPagesEntity=new CmsPagesEntity();
        cmsPagesEntity.setLayOut(cmsPageDto.getCmsPageId());
         if (!CommonUtil.isNullOrEmpty(cmsPageDto.getPageTitle())){
                  cmsPagesEntity.setCmsPageTranslation(getCmsPageTranslationEntity(cmsPageDto, cmsPagesEntity, localeDto));
        }
        return cmsPagesEntity;
    }
    public static CmsPageTranslationEntity mapToUpdateEntity(CmsPageDto cmsPageDto, CmsPagesEntity cmsPagesEntity) {
             CmsPageTranslationEntity cmsPageTranslationEntity = getCmsPageTranslationEntityTest(cmsPageDto, cmsPagesEntity);
        cmsPageTranslationEntity.setCmsPages(cmsPagesEntity);
        return cmsPageTranslationEntity;
    }
    private static List<CmsPageTranslationEntity> getCmsPageTranslationEntity(CmsPageDto cmsPageDto,
                                                                              CmsPagesEntity cmsPagesEntity,
                                                                              List<LocaleEntity> localeDto) {
       List<CmsPageTranslationEntity> cmsPageTranslationEntityList=new ArrayList<>();
        for (LocaleEntity code : localeDto) {
            CmsPageTranslationEntity cmsPageTranslationEntity=new CmsPageTranslationEntity();
            cmsPageTranslationEntity.setPageTitle(cmsPageDto.getPageTitle());
            cmsPageTranslationEntity.setCmsPages(cmsPagesEntity);
            cmsPageTranslationEntity.setHtmlContent(cmsPageDto.getHtmlContent());
            cmsPageTranslationEntity.setLocale(code.getCode());
            cmsPageTranslationEntity.setMetaTitle(cmsPageDto.getMetaTitle());
            cmsPageTranslationEntity.setMetaDescription(cmsPageDto.getMetaDescription());
            cmsPageTranslationEntity.setUrlKey(cmsPageDto.getUrlKey());
            cmsPageTranslationEntity.setMetaKeywords(cmsPageDto.getMetaKeywords());
            cmsPageTranslationEntityList.add(cmsPageTranslationEntity);
        }

        return cmsPageTranslationEntityList;
    }

    private static CmsPageTranslationEntity getCmsPageTranslationEntityTest(CmsPageDto cmsPageDto, CmsPagesEntity cmsPagesEntity) {
        CmsPageTranslationEntity cmsPageTranslationEntity=new CmsPageTranslationEntity();
        cmsPageTranslationEntity.setPageTitle(cmsPageDto.getPageTitle());
        cmsPageTranslationEntity.setCmsPages(cmsPagesEntity);
        cmsPageTranslationEntity.setHtmlContent(cmsPageDto.getHtmlContent());
        cmsPageTranslationEntity.setLocale(cmsPageDto.getLocale());
        cmsPageTranslationEntity.setMetaTitle(cmsPageDto.getMetaTitle());
        cmsPageTranslationEntity.setMetaDescription(cmsPageDto.getMetaDescription());
        cmsPageTranslationEntity.setUrlKey(cmsPageDto.getUrlKey());
        cmsPageTranslationEntity.setMetaKeywords(cmsPageDto.getMetaKeywords());

        return cmsPageTranslationEntity;
    }

    public static CmsPageDto mapToDto(CmsPageTranslationEntity saveCmsPageEntity) {
                    CmsPageDto cmsPageDto = new CmsPageDto();
                    cmsPageDto.setCmsPageId(saveCmsPageEntity.getCmsPages().getCmsPageId());
                    cmsPageDto.setPageTitle(saveCmsPageEntity.getPageTitle());
                    cmsPageDto.setHtmlContent(saveCmsPageEntity.getHtmlContent());
                    cmsPageDto.setLocale(saveCmsPageEntity.getLocale());
                    cmsPageDto.setMetaTitle(saveCmsPageEntity.getMetaTitle());
                    cmsPageDto.setMetaDescription(saveCmsPageEntity.getMetaDescription());
                    cmsPageDto.setUrlKey(saveCmsPageEntity.getUrlKey());
                    cmsPageDto.setMetaKeywords(saveCmsPageEntity.getMetaKeywords());
                    return cmsPageDto;
    }

    public static CmsPageTranslationEntity mapToUpdateDto(CmsPageTranslationEntity saveCmsPageEntity, CmsPageDto cmsPageDto) {
        saveCmsPageEntity.setPageTitle(cmsPageDto.getPageTitle());
        saveCmsPageEntity.setHtmlContent(cmsPageDto.getHtmlContent());
        saveCmsPageEntity.setLocale(cmsPageDto.getLocale());
        saveCmsPageEntity.setMetaTitle(cmsPageDto.getMetaTitle());
        saveCmsPageEntity.setMetaDescription(cmsPageDto.getMetaDescription());
        saveCmsPageEntity.setUrlKey(cmsPageDto.getUrlKey());
        saveCmsPageEntity.setMetaKeywords(cmsPageDto.getMetaKeywords());
        return saveCmsPageEntity;
    }

    public static CmsPagesEntity compareToEntity(CmsPagesEntity cmsPagesEntity, CmsPageDto cmsPageDto, List<LocaleEntity> localeDto) {
        List<String> listOfLocale = localeDto.stream()
                .map(LocaleEntity::getCode)
                .filter(locale -> cmsPagesEntity.getCmsPageTranslation().stream()
                        .anyMatch(localeCode -> !localeCode.getLocale().equalsIgnoreCase(locale)))
                .collect(Collectors.toList());
        if (CommonUtil.isNullOrEmpty(listOfLocale)){
            return cmsPagesEntity;
        }
         cmsPagesEntity.setLayOut(cmsPageDto.getCmsPageId());
        if (!CommonUtil.isNullOrEmpty(cmsPageDto.getPageTitle())) {
            cmsPagesEntity.setCmsPageTranslation(updateCmsPageTranslationEntity(cmsPageDto, cmsPagesEntity, listOfLocale));
        }
        return cmsPagesEntity;
    }
    private static List<CmsPageTranslationEntity> updateCmsPageTranslationEntity(CmsPageDto cmsPageDto,
                                                                                 CmsPagesEntity cmsPagesEntity, List<String> localeDto) {
        List<CmsPageTranslationEntity> cmsPageTranslationEntityList=new ArrayList<>();
        for (String code : localeDto) {
            CmsPageTranslationEntity cmsPageTranslationEntity=new CmsPageTranslationEntity();
            cmsPageTranslationEntity.setPageTitle(cmsPageDto.getPageTitle());
            cmsPageTranslationEntity.setCmsPages(cmsPagesEntity);
            cmsPageTranslationEntity.setHtmlContent(cmsPageDto.getHtmlContent());
            cmsPageTranslationEntity.setLocale(code);
            cmsPageTranslationEntity.setMetaTitle(cmsPageDto.getMetaTitle());
            cmsPageTranslationEntity.setMetaDescription(cmsPageDto.getMetaDescription());
            cmsPageTranslationEntity.setUrlKey(cmsPageDto.getUrlKey());
            cmsPageTranslationEntity.setMetaKeywords(cmsPageDto.getMetaKeywords());
            cmsPageTranslationEntityList.add(cmsPageTranslationEntity);
        }

        return cmsPageTranslationEntityList;
    }

    public static Sort createSort(CmsPageDto cmsPageDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(cmsPageDto.getCmsPageId())) {
            if (cmsPageDto.getCmsPageId().equals("ASC")) {
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (cmsPageDto.getCmsPageId().equals("DESC")) {
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
       // Utils.addSortOrder(orders, "cmsPageTranslation.pageTitle", cmsPageDto.getPageTitle());
       // Utils.addSortOrder(orders, "cmsPageTranslation.urlKey", cmsPageDto.getUrlKey());
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);

    }
}
