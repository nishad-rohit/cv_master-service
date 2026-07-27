package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.CmsPageDto;
import org.canivora.entity.CmsPageTranslationEntity;
import org.canivora.entity.CmsPagesEntity;
import org.canivora.entity.LocaleEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.CmsPageMapper;
import org.canivora.repository.CmsPageTranslationRepository;
import org.canivora.repository.CmsPagesRepository;
import org.canivora.repository.LocaleRepository;
import org.canivora.service.ChannelService;
import org.canivora.service.CmsPageService;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.ChannelDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CmsPageServiceImpl implements CmsPageService {
    private final CmsPagesRepository cmsPagesRepository;
    private final CmsPageTranslationRepository cmsPageTranslationRepository;
    private final LocaleRepository localeRepository;
    private final ChannelService channelService;

    @Override
    public RequestWrapperDTO<CmsPageDto, CmsPageDto> addCmsPage(CmsPageDto cmsPageDto) {
        try {
        if (isCmsPageDtoInvalidToCreate(cmsPageDto)) {
            throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getCode(), Domain.PRODUCT.getDescription()),
                    Error.ERROR_CREATE.getCode());
        }
            List<LocaleEntity> localeDto =  localeRepository.findByIsDeleted(Boolean.FALSE);
            if (CommonUtil.isNullOrEmpty(localeDto)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

        Optional<CmsPageTranslationEntity> cmsPageTranslationEntity=cmsPageTranslationRepository.findByPageTitle(cmsPageDto.getPageTitle());
        if (!CommonUtil.isNullOrEmpty(cmsPageTranslationEntity)) {
            throw new DuplicateRecordException(MasterConstants.DUPLICATE_PAGE_IN_REQUEST);
        }
            Optional<CmsPageTranslationEntity> cmsPageTranslationUrlKey=cmsPageTranslationRepository.findByUrlKey(cmsPageDto.getUrlKey());
            if (!CommonUtil.isNullOrEmpty(cmsPageTranslationUrlKey)) {
                throw new DuplicateRecordException(MasterConstants.DUPLICATE_URL_KEY_IN_REQUEST);
            }

        CmsPagesEntity saveCmsPageEntity=cmsPagesRepository.save(CmsPageMapper.mapToEntity(cmsPageDto, localeDto));
        if (CommonUtil.isNullOrEmpty(saveCmsPageEntity)) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CMS_PAGES.getDescription(),
                    CmsPageMapper.mapToDto(saveCmsPageEntity.getCmsPageTranslation().get(0)) , Domain.CMS_PAGES.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_CMS_PAGES_SUCCESS_MSG));
        }catch (DuplicateRecordException e){
            throw new DuplicateRecordException(e.getMessage());
        }catch (Exception ex) {
        if (ex.getCause() instanceof ConstraintViolationException &&
                StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
            throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
        }
        throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                Error.ERROR_INVALID_REQ.getCode());
    }
}

    private boolean isCmsPageDtoInvalidToCreate(CmsPageDto cmsPageDto) {
        return cmsPageDto == null || CommonUtil.isNullOrEmpty(cmsPageDto.getPageTitle()) ||
                CommonUtil.isNullOrEmpty(cmsPageDto.getHtmlContent()) || CommonUtil.isNullOrEmpty(cmsPageDto.getUrlKey());
    }

    @Override
    public RequestWrapperDTO<Object, List<CmsPageDto>> getAllCmsPage(int page, int size, String locale) {
        try {
            Page<CmsPageTranslationEntity> cmsPagesList=null;
            if (!CommonUtil.isNullOrEmpty(locale)) {
                  cmsPagesList = cmsPageTranslationRepository.findByLocale(locale, Utils.getPageRequest(page, size,
                          MasterConstants.CMS_PAGE_ID));
            }
            if (CommonUtil.isNullOrEmpty(locale)) {
                cmsPagesList = cmsPageTranslationRepository.findAll(Utils.getPageRequest(page, size, MasterConstants.CMS_PAGE_ID));
            }

            if (cmsPagesList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(cmsPagesList);
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CMS_PAGES.getDescription(),
                    cmsPagesList.stream().map(CmsPageMapper::mapToDto).collect(Collectors.toList()), Domain.CMS_PAGES.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception ex) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, CmsPageDto> getCmsPageById(String cmsPageId) {
        try {
            if (CommonUtil.isNullOrEmpty(cmsPageId)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<CmsPageTranslationEntity> cmsPageList = cmsPageTranslationRepository.findAll().stream().filter(s1 ->
                    s1.getCmsPages().getCmsPageId().equals(cmsPageId)).collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(cmsPageList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(cmsPageId, Domain.CMS_PAGES.getDescription(),
                    CmsPageMapper.mapToDto(cmsPageList.get(0)), Domain.CMS_PAGES.getDescription(),
                     Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception ex) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<CmsPageDto, CmsPageDto> updateCmsPage(CmsPageDto cmsPageDto) {
        try {
            if (CommonUtil.isNullOrEmpty(cmsPageDto.getCmsPageId())){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            CmsPagesEntity cmsPagesEntity = cmsPagesRepository.findById(cmsPageDto.getCmsPageId())
                                                                                      .orElseThrow(NoRecordsFoundException::new);

                List<CmsPageTranslationEntity> productReviewList = cmsPageTranslationRepository.findAll().stream().filter(s1 ->
                        s1.getCmsPages().getCmsPageId().equals(cmsPageDto.getCmsPageId()) &&
                                cmsPageDto.getLocale().equalsIgnoreCase(s1.getLocale())).collect(Collectors.toList());
                if (CommonUtil.isNullOrEmpty(productReviewList)) {
                    List<LocaleEntity> localeDto =  localeRepository.findByIsDeleted(Boolean.FALSE);
                    if (CommonUtil.isNullOrEmpty(localeDto)){
                        throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
                    }
                    CmsPagesEntity saveCmsPageEntity=cmsPagesRepository.save(CmsPageMapper.
                            compareToEntity(cmsPagesEntity, cmsPageDto, localeDto));
                    if (CommonUtil.isNullOrEmpty(saveCmsPageEntity)){
                        throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
                    }

                    return CommonRequestWrapperUtil.buildRequestWrapper(cmsPageDto, Domain.CMS_PAGES.getDescription(),
                            CmsPageMapper.mapToDto(saveCmsPageEntity.getCmsPageTranslation().get(0)) ,
                            Domain.CMS_PAGES.getDescription(),
                            Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_CMS_PAGES_SUCCESS_MSG));
                }
                CmsPageTranslationEntity cmsPageTranslationEntity = productReviewList.get(0);
            if (!productReviewList.stream().anyMatch(entity -> entity.getLocale().equals(cmsPageDto.getLocale()))) {
                CmsPageTranslationEntity saveCmsPageEntity=cmsPageTranslationRepository.save(CmsPageMapper.
                        mapToUpdateEntity(cmsPageDto, cmsPagesEntity));
                if (CommonUtil.isNullOrEmpty(saveCmsPageEntity)) {
                    throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
                }
                 return CommonRequestWrapperUtil.buildRequestWrapper(cmsPageDto, Domain.CMS_PAGES.getDescription(),
                         CmsPageMapper.mapToDto(saveCmsPageEntity), Domain.CMS_PAGES.getDescription(), Utils.getStatus(HttpStatus.OK,
                                 MasterConstants.UPDATED_CMS_PAGES_SUCCESS_MSG));
            }
                CmsPageTranslationEntity saveCmsPageTranslationEntity = cmsPageTranslationRepository.save(CmsPageMapper.mapToUpdateDto(
                        cmsPageTranslationEntity, cmsPageDto));
                if (CommonUtil.isNullOrEmpty(saveCmsPageTranslationEntity)) {
                    throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                            Error.ERROR_INVALID_REQ.getCode());
                }
            return CommonRequestWrapperUtil.buildRequestWrapper(cmsPageDto, Domain.CMS_PAGES.getDescription(),
                    CmsPageMapper.mapToDto(saveCmsPageTranslationEntity), Domain.CMS_PAGES.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_CMS_PAGES_SUCCESS_MSG));

            }catch (RecordNotFoundException ex) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        } catch (CustomGlobalException ex) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteCmsPageById(String cmsPageId) {
        try {
            if (StringUtils.isBlank(cmsPageId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Optional<CmsPagesEntity> productReviewList = cmsPagesRepository.findById(cmsPageId);
            if (productReviewList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            cmsPagesRepository.deleteById(cmsPageId);
             return CommonRequestWrapperUtil.buildRequestWrapper(cmsPageId, Domain.CMS_PAGES.getDescription(),
                    null, Domain.CMS_PAGES.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_CMS_PAGES_SUCCESS_MSG));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, CmsPageDto> getCmsPageByUrlAndLocale(String cmsUrl, String locale) {
        try {
            if (CommonUtil.isNullOrEmpty(cmsUrl)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            List<CmsPageTranslationEntity> cmsPageList = cmsPageTranslationRepository.findAll().stream()
                     .filter(s1 -> s1.getUrlKey().equals(cmsUrl.trim()) && s1.getLocale().equals(locale))
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(cmsPageList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(cmsUrl, Domain.CMS_PAGES.getDescription(),
                    CmsPageMapper.mapToDto(cmsPageList.get(0)), Domain.CMS_PAGES.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } catch (Exception ex) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<CmsPageDto>> searchCmsPage(String faqQuery, CmsPageDto cmsPageDto, 
    		String locale, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(faqQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<CmsPageTranslationEntity> faqEntities= cmsPageTranslationRepository.searchCmsPageTranslations(faqQuery, locale,
            		PageRequest.of(page, size, CmsPageMapper.createSort(cmsPageDto)));
            if (CommonUtil.isNullOrEmpty(faqEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(faqEntities);

            return CommonRequestWrapperUtil.buildRequestWrapper(faqQuery, Domain.FAQ.getDescription(),
                    faqEntities.stream().map(CmsPageMapper::mapToDto)
                    .sorted(cmsPageDto.getPageTitle() == null 
                    ? (faq1, faq2) -> 0 // No sorting, natural order
                    : cmsPageDto.getPageTitle().equalsIgnoreCase("ASC") 
                        ? Comparator.comparing(CmsPageDto::getPageTitle)
                        : Comparator.comparing(CmsPageDto::getPageTitle).reversed())
            		.sorted(cmsPageDto.getUrlKey() == null 
                    ? (faq1, faq2) -> 0 // No sorting, natural order
                    : cmsPageDto.getUrlKey().equalsIgnoreCase("ASC") 
                        ? Comparator.comparing(CmsPageDto::getUrlKey)
                        : Comparator.comparing(CmsPageDto::getUrlKey).reversed())
                    .collect(Collectors.toList()), Domain.FAQ.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }catch (CustomGlobalException e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<CmsPageDto, List<CmsPageDto>> sortPage(CmsPageDto cmsPageDto, String locale, int page, int size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<CmsPagesEntity> faqEntities = cmsPagesRepository.findByCmsPageTranslationLocale(locale,
                    PageRequest.of(page, size, CmsPageMapper.createSort(cmsPageDto)));
            if (faqEntities.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<CmsPageDto> faqDtos = faqEntities.stream()
                    .flatMap(cmsPagesEntity -> cmsPagesEntity.getCmsPageTranslation().stream())
                    .filter(cmsPageTranslationEntity -> cmsPageTranslationEntity.getLocale().equals(locale))
                    .map(CmsPageMapper::mapToDto)
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(faqDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(faqEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(cmsPageDto, Domain.CMS_PAGES.getDescription(),
                    faqDtos, Domain.CMS_PAGES.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<CmsPageDto>> exportAllCmsPage() {
        try {
            List<CmsPageTranslationEntity> cmsPagesList=null;
            ChannelDto channelDto=channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
            if (CommonUtil.isNullOrEmpty(channelDto)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(channelDto.getLocale())) {
                cmsPagesList = cmsPageTranslationRepository.findByLocale(Sort.by(Sort.Direction.ASC, MasterConstants.CREATED_AT),
                		channelDto.getDefaultLocale());
            }

            if (cmsPagesList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CMS_PAGES.getDescription(),
                    cmsPagesList.stream()
                    .map(CmsPageMapper::mapToDto).collect(Collectors.toList()), Domain.CMS_PAGES.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception ex) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }
}
