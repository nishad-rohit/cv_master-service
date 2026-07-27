package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.entity.MenuEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.MenuMapper;
import org.canivora.repository.MenuRepository;
import org.canivora.service.ChannelService;
import org.canivora.service.LocaleService;
import org.canivora.service.MenuService;
import org.canivora.specification.MenuSpecification;
import org.canivora.utils.AmazonS3Config;
import org.canivora.utils.ImageConverterUtils;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.ChannelDto;
import org.canivora.dto.LocaleDto;
import org.canivora.dto.MenuDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.Status;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.*;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {
    private final MenuRepository menuRepository;
    private final ChannelService channelService;
    @Value("${amazon.s3.properties.bucket-name}")
    private String bucketName;

    @Value("${amazon.s3.properties.menu-folder}")
    private String categoryFolder;

    @Value("${amazon.s3.properties.endpoint-url}")
    private String endpointS3Url;

    private final AmazonS3Config amazonS3Config;
    private final LocaleService localeService;

    @Override
    public RequestWrapperDTO<MenuDto, MenuDto> addMenu(MenuDto menuDto) {
        try {
            RequestWrapperDTO<Object, List<LocaleDto>> localeDtoRequestWrapperDTO=localeService.getAllLocale();
            List<LocaleDto> localeDto =  localeDtoRequestWrapperDTO.getResponse().get(Domain.LOCALE.getDescription());
            if (CommonUtil.isNullOrEmpty(localeDto)){
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(menuDto.getParentId())){
                List<MenuEntity> menuTitleEntity=menuRepository.findByParentIdAndMenuTranslationTitle(menuDto.getParentId(), menuDto.getTitle());
                if (!CommonUtil.isNullOrEmpty(menuTitleEntity)){
                    throw new DuplicateRecordException(MasterConstants.DUPLICATE_MENU_TITLE_SUCCESS_MSG);
                }
                List<MenuEntity> menuURLEntity=menuRepository.findByParentIdAndMenuUrl(menuDto.getParentId(), menuDto.getMenuUrl());
                if (!CommonUtil.isNullOrEmpty(menuURLEntity)){
                    throw new DuplicateRecordException(MasterConstants.DUPLICATE_MENU_URL_SUCCESS_MSG);
                }
            }


            MenuEntity menuEntity=menuRepository.save(MenuMapper.mapToEntity(menuDto, localeDto));
            if (CommonUtil.isNullOrEmpty(menuEntity)){
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(menuDto, Domain.MENU.getDescription(),
                    MenuMapper.mapToDto(menuEntity, null), Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.ADDED_MENU_SUCCESS_MSG));
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new DuplicateRecordException(ex.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<MenuDto>> getAllMenu(Integer page, Integer size, String locale) {
        try {
            Page<MenuEntity> savedMenuList = menuRepository.findAll(Utils.getPageRequest(page, size, MasterConstants.CREATED_AT));
            if (CommonUtil.isNullOrEmpty(savedMenuList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedMenuList);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.MENU.getDescription(),
                    savedMenuList.stream().map(localeMap -> MenuMapper.mapToDto(localeMap, locale)).collect(Collectors.toList()),
                    Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<MenuDto, MenuDto> updateMenu(MenuDto menuDto) {
        try {
            MenuEntity existMenu=menuRepository.findById(menuDto.getMenuId()).orElseThrow(RecordNotFoundException::new);

        MenuEntity menuEntity=menuRepository.save(MenuMapper.compareToEntity(menuDto, existMenu));
        if (CommonUtil.isNullOrEmpty(menuEntity)){
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
        return CommonRequestWrapperUtil.buildRequestWrapper(menuDto, Domain.MENU.getDescription(),
                MenuMapper.mapToDto(menuEntity, null), Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.OK,
                        MasterConstants.UPDATED_MENU_SUCCESS_MSG));
    } catch (Exception ex) {
        if (ex.getCause() instanceof ConstraintViolationException &&
                StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
            throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
        }
        throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                Error.ERROR_INVALID_REQ.getCode());
    }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteMenuById(String menuId) {
        try {
            if (StringUtils.isBlank(menuId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
                MenuEntity savedMenuEntity =menuRepository.findById(menuId).orElseThrow(() ->
                        new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedMenuEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            menuRepository.deleteById(menuId);
            return CommonRequestWrapperUtil.buildRequestWrapper(menuId, Domain.MENU.getDescription(),
                    null, Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.DELETED_MENU_SUCCESS_MSG));

        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> uploadMenuImageAndIcon(String menuId, MultipartFile categoryIcon) {
         try {
            MenuEntity menuEntity = menuRepository.findById(menuId)
                    .orElseThrow(RecordNotFoundException::new);
            if (!categoryIcon.isEmpty() && !CommonUtil.isNullOrEmpty(categoryIcon)){
                File categoryIconFile = ImageConverterUtils.convertMultiPartToFile(categoryIcon);
                String categoryIconFileName =categoryFolder+menuId+"/"+"icon"+"/"+categoryIcon.getOriginalFilename();
                ImageConverterUtils.uploadFileTos3bucket(categoryIconFileName, categoryIconFile, bucketName, amazonS3Config);
                String categoryIconFileUrl=  endpointS3Url+categoryIconFileName;
                menuEntity.setIconPath(categoryIconFileUrl);
            }
             if (!CommonUtil.isNullOrEmpty(menuEntity)){
                 MenuEntity menu=  menuRepository.save(menuEntity);
                 if (!CommonUtil.isNullOrEmpty(menu.getIconPath())){

                     return CommonRequestWrapperUtil.buildRequestWrapper(menuId, Domain.MENU.getDescription(),
                             null, Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.UPLOADED_MENU_SUCCESS_MSG));
                 }
             }
             return CommonRequestWrapperUtil.buildRequestWrapper(menuId, Domain.MENU.getDescription(),
                     null, Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.NOT_FOUND, MasterConstants.UPLOADED_MENU_FAILED_MSG));
        }catch (RecordNotFoundException dre) {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<String, MenuDto> findByMenuId(String menuId, String locale) {
        try {
            if (StringUtils.isBlank(menuId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            MenuEntity savedMenuEntity =  null;
            if (!CommonUtil.isNullOrEmpty(locale)){
                savedMenuEntity = menuRepository.findByMenuIdAndMenuTranslationLocale(menuId, locale).orElseThrow(() ->
                        new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            }else {
                savedMenuEntity = menuRepository.findById(menuId).orElseThrow(() -> new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(),
                        Error.ERROR_NO_RECORD.getCode()));
            }
            if (CommonUtil.isNullOrEmpty(savedMenuEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(menuId, Domain.MENU.getDescription(),
                    MenuMapper.mapToDto(savedMenuEntity, locale), Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<MenuDto>> findChildMenuWithParentId(String locale) {
        try {

            List<MenuEntity> menuEntities = menuRepository.findByStatus(Status.ACTIVE);
            if (menuEntities.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
            }
            if (CommonUtil.isNullOrEmpty(locale)){
                ChannelDto channelDto=channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
                if (CommonUtil.isNullOrEmpty(channelDto)){
                    throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
                }
                locale= channelDto.getDefaultLocale();
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(locale, Domain.MENU.getDescription(),
                     MenuMapper.mapToChildMenuWithParent(menuEntities, locale), Domain.MENU.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (RecordNotFoundException dre) {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        }
    }
    @Override
    public RequestWrapperDTO<String, List<MenuDto>> findMenuByLocale(String locale) {
        try {
            if (StringUtils.isBlank(locale) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             Page<MenuEntity> savedMenuEntity = menuRepository.findByMenuTranslationLocale(locale, null);
            if (CommonUtil.isNullOrEmpty(savedMenuEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(locale, Domain.MENU.getDescription(),
                    savedMenuEntity.stream().map(localeMap ->MenuMapper.mapToDto(localeMap, locale)).collect(Collectors.toList()),
                    Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<MenuDto>> searchMenu(String menuQuery, MenuDto menuDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(menuQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<MenuEntity>  menuEntityList= menuRepository.searchMenu(menuQuery, PageRequest.of(page, size, MenuMapper.createSort(menuDto)));
            if (CommonUtil.isNullOrEmpty(menuEntityList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(menuEntityList);

            return CommonRequestWrapperUtil.buildRequestWrapper(menuQuery, Domain.MENU.getDescription(),
                    menuEntityList.stream().map(localeMap -> MenuMapper.mapToDto(localeMap, null)).collect(Collectors.toList()),
                    Domain.MENU.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<MenuDto, List<MenuDto>> sortMenu(MenuDto menuDto, int page, int size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<MenuEntity> savedLocaleList = menuRepository.findByMenuTranslationLocale(menuDto.getLocale(), 
            		PageRequest.of(page, size, MenuMapper.createSort(menuDto)));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<MenuDto> sliderDtos = savedLocaleList.stream().map(localeMap -> MenuMapper.mapToDto(localeMap, menuDto.getLocale()))
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(sliderDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(menuDto, Domain.MENU.getDescription(),
                    sliderDtos, Domain.MENU.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<MenuDto>> filterMenu(Integer position, Status status, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Specification<MenuEntity> menuEntitySpecification= MenuSpecification.filterByPositionAndStatus(position, status);
            Page<MenuEntity> savedLocaleList = menuRepository.findAll(menuEntitySpecification,
                    Utils.getPageRequest(page, size, MasterConstants.CREATED_AT));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<MenuDto> sliderDtos = savedLocaleList.stream().map(localeMap -> MenuMapper.mapToDto(localeMap, null))
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(sliderDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.MENU.getDescription(),
                    sliderDtos, Domain.MENU.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

}
