package org.canivora.service;

import org.canivora.dto.CmsPageDto;
import org.canivora.dto.RequestWrapperDTO;

import javax.validation.Valid;
import java.util.List;

public interface CmsPageService {
    RequestWrapperDTO<CmsPageDto, CmsPageDto> addCmsPage(CmsPageDto cmsPageDto);
    RequestWrapperDTO<Object, List<CmsPageDto>> getAllCmsPage(int page, int size, String locale);
    RequestWrapperDTO<Object, CmsPageDto> getCmsPageById(@Valid String cmsPageId);
    RequestWrapperDTO<CmsPageDto, CmsPageDto> updateCmsPage(CmsPageDto cmsPageDto);
    RequestWrapperDTO<String, Object> deleteCmsPageById(@Valid String cmsPageId);
    RequestWrapperDTO<Object, CmsPageDto> getCmsPageByUrlAndLocale(@Valid String cmsUrl, String locale);
    RequestWrapperDTO<String, List<CmsPageDto>> searchCmsPage(String faqQuery, CmsPageDto cmsPageDto, String locale, Integer page, Integer size);

    RequestWrapperDTO<CmsPageDto, List<CmsPageDto>> sortPage(CmsPageDto cmsPageDto, String locale, int page, int size);

    RequestWrapperDTO<Object, List<CmsPageDto>> exportAllCmsPage();
}
