package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.entity.ThemeEntity;
import org.canivora.entity.ThemeFooterEntity;
import org.canivora.entity.ThemeKeyValueEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.enums.ThemeFooterType;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.ThemeMapper;
import org.canivora.repository.ThemeFooterRepository;
import org.canivora.repository.ThemeFooterValueRepository;
import org.canivora.repository.ThemeRepository;
import org.canivora.service.ThemeService;
import org.canivora.serviceImpl.integration.ProductServiceImpl;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.ThemeDto;
import org.canivora.dto.product.ProductDto;
import org.canivora.dto.product.ProductFilterDto;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.AmazonS3Config;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.ImageConverterUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ThemeServiceImpl implements ThemeService {
    private final ThemeRepository themeRepository;
    private final ThemeFooterRepository themeFooterRepository;
    private final ThemeFooterValueRepository themeFooterValueRepository;
    private final ProductServiceImpl productClient;

    @Value("${amazon.s3.properties.bucket-name}")
    private String bucketName;

    @Value("${amazon.s3.properties.specification-card-folder}")
    private String specificationCardFolder;
    @Value("${amazon.s3.properties.home_brand-folder}")
    private String homeBrandFolder;
    @Value("${amazon.s3.properties.about-home-folder}")
    private String aboutHomeFolder;
    @Value("${amazon.s3.properties.endpoint-url}")
    private String endpointS3Url;
    
    private final AmazonS3Config amazonS3Config;
    
    @Value("${amazon.s3.properties.banner-folder}")
    private String bannerFolder;

    @Value("${amazon.s3.properties.logo-folder}")
    private String logoFolder;
    
    @Override
    public RequestWrapperDTO<ThemeDto, ThemeDto> addTheme(ThemeDto themeDto) {
        try {
            if (isThemeDtoInvalidToCreate(themeDto)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), "Slider"),
                        Error.ERROR_CREATE.getCode());
            }
            ThemeEntity themeEntity=themeRepository.save(ThemeMapper.mapToEntity(themeDto));
            if (CommonUtil.isNullOrEmpty(themeEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.THEME.getDescription(),
                    ThemeMapper.mapToThemeDto(themeEntity, themeDto.getLocale(), null), org.canivora.enums.Domain.THEME.getDescription(),
                    Utils.getStatus(HttpStatus.OK,
                            MasterConstants.ADDED_THEME_SUCCESS_MSG));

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
    public RequestWrapperDTO<String, ThemeDto> getThemeById(String themeId, String locale, String userId) {
        try {
            if (StringUtils.isBlank(themeId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            ThemeEntity themeEntity = themeRepository.findByThemeId(themeId);
            if (CommonUtil.isNullOrEmpty(themeEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            ProductFilterDto filter = new ProductFilterDto();
            
            Optional<String> categoryId = themeEntity.getThemeFooter()
            	    .stream()
            	    .map(ThemeFooterEntity::getCategoryId) 
            	    .filter(Objects::nonNull)
            	    .findFirst();
            
             Optional<List<ThemeKeyValueEntity>> keyValueList = themeEntity.getThemeFooter()
            	    .stream()
            	    .map(ThemeFooterEntity::getThemeKeyValue) 
            	    .filter(Objects::nonNull)
            	    .findFirst();
            
             Map<String, List<String>> attributeValue = keyValueList
                     .orElse(Collections.emptyList()) // Ensure it's not null
                     .stream()
                     .collect(Collectors.toMap(
                         ThemeKeyValueEntity::getKey, // Extract key
                         entity -> new ArrayList<>(List.of(entity.getValue())), // Convert value to List
                         (existing, replacement) -> { 
                             existing.addAll(replacement); // Merge duplicate keys
                             return existing;
                         }
                     ));
             	filter.setPage(0);
            	filter.setSize(10);
            //	filter.setCurrencyCode("AED");
            	filter.setLocale(locale);
           // 	filter.setAttributeValue(attributeValue);
            	filter.setUserId(userId);
             filter.setCategoryId(categoryId.map(List::of).orElseGet(ArrayList::new));
             List<ProductDto> filterProductList = null;
             if (!themeEntity.getType().equals(ThemeFooterType.STATIC_CONTENT) 
            		 && !themeEntity.getType().equals(ThemeFooterType.SERVICES_CONTENT)) {
	             try {
	            	 filterProductList = productClient.getFilteredProduct(filter);
	             }
	             catch (Exception e) {
	            	 log.debug(e.getMessage());
	             }
             }
             return CommonRequestWrapperUtil.buildRequestWrapper(themeId, org.canivora.enums.Domain.THEME.getDescription(),
                    ThemeMapper.mapToThemeDto(themeEntity, locale, filterProductList), 
                    org.canivora.enums.Domain.THEME.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.SUCCESS));

        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    @Modifying
    @Transactional
    public RequestWrapperDTO<ThemeDto, ThemeDto> updateTheme(ThemeDto themeDto) {
        try {
            if (StringUtils.isBlank(themeDto.getThemeId()) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            ThemeEntity themeEntity = themeRepository.findByThemeId(themeDto.getThemeId());
            if (CommonUtil.isNullOrEmpty(themeEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            
            ThemeEntity savedThemeEntity=themeRepository.save(ThemeMapper.compareToEntity(themeEntity, themeDto, themeFooterValueRepository));
            
            if (CommonUtil.isNullOrEmpty(savedThemeEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(themeDto, org.canivora.enums.Domain.THEME.getDescription(),
                    ThemeMapper.mapToThemeDto(savedThemeEntity, themeDto.getLocale(), null),
                    org.canivora.enums.Domain.THEME.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.UPDATED_THEME_SUCCESS_MSG));
        } catch(DuplicateRecordException e) {
         	if (e.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) e.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
        	 throw new DuplicateRecordException(e.getMessage());
        } catch (Exception e)
        {
             throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<ThemeDto>> getAllTheme(String locale, int page, int size) {
        try {
            Page<ThemeEntity> themeEntities = themeRepository.findAll(Utils.getPageRequest(page, size, MasterConstants.THEME_ID));
            if (CommonUtil.isNullOrEmpty(themeEntities)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(themeEntities);

            if (!CommonUtil.isNullOrEmpty(locale)){
                return CommonRequestWrapperUtil.buildRequestWrapper(null, org.canivora.enums.Domain.THEME.getDescription(),
                		themeEntities.stream().
                		filter(theme -> 
                		theme.getThemeFooter() != null && 
                		theme.getThemeFooter().stream().allMatch(e -> e.getLocale().equalsIgnoreCase(locale))).
                		map(e -> ThemeMapper.mapToThemeDtoList(e, locale)).
                		collect(Collectors.toList()) , org.canivora.enums.Domain.THEME.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, org.canivora.enums.Domain.THEME.getDescription(),
                    themeEntities.stream().map(e -> ThemeMapper.mapToThemeDtoList(e, locale)).collect(Collectors.toList()),
                     org.canivora.enums.Domain.THEME.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }
    @Override
    public RequestWrapperDTO<String, Object> deleteThemeById(String themeId) {
        try {

            ThemeEntity themeEntity = themeRepository.findById(themeId).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(themeEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            themeRepository.deleteById(themeId);

        return CommonRequestWrapperUtil.buildRequestWrapper(themeId, org.canivora.enums.Domain.THEME.getDescription(),
                null, org.canivora.enums.Domain.THEME.getDescription(), Utils.getStatus(HttpStatus.OK,
                        MasterConstants.DELETED_THEME_SUCCESS_MSG));
    } catch (Exception e)
    {
        throw new RecordNotFoundException( Error.ERROR_NOT_EXIST.getDescription());
    }    }


    private boolean isThemeDtoInvalidToCreate(ThemeDto themeDto) {
        return themeDto == null || CommonUtil.isNullOrEmpty(themeDto.getChannelId()) || CommonUtil.isNullOrEmpty(themeDto.getLocale());
    }

	@Override
	public RequestWrapperDTO<ThemeDto, List<ThemeDto>> sortTheme(ThemeDto themeDto) {
        try {
            if (CommonUtil.isNullOrEmpty(themeDto.getPage()) || CommonUtil.isNullOrEmpty(themeDto.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            
            List<ThemeEntity> savedLocaleList = themeRepository.findAll();
           
            PageRequest pageable = Utils.getPageRequest(themeDto.getPage(), themeDto.getSize(),
            		ThemeMapper.createSort(themeDto));
            List<ThemeDto> filteredThemes = savedLocaleList.stream()
            	.map(e -> ThemeMapper.mapToThemeDtoList(e, themeDto.getLocale()))
                .filter(e -> e.getLocale() != null && e.getLocale().equalsIgnoreCase(themeDto.getLocale()))
                .sorted(ThemeMapper.getComparator(pageable.getSort()))
                .collect(Collectors.toList());

            // Create a sublist for the current page
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), filteredThemes.size());
            List<ThemeDto> paginatedThemes = filteredThemes.subList(start, end);

            // Convert the sublist to a Page object
            Page<ThemeDto> responsePage = new PageImpl<>(paginatedThemes, pageable, filteredThemes.size());

            
            if (CommonUtil.isNullOrEmpty(savedLocaleList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getCode());
            }
            
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(responsePage);
            return CommonRequestWrapperUtil.buildRequestWrapper(themeDto, org.canivora.enums.Domain.LOCALE.getDescription(),
            		responsePage.get().collect(Collectors.toList()) ,
            	org.canivora.enums.Domain.LOCALE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }
	
	@Override
	public RequestWrapperDTO<ThemeDto, List<ThemeDto>> searchTheme(ThemeDto themeDto, String searchTheme) {
        try {
            if (CommonUtil.isNullOrEmpty(themeDto.getPage()) || CommonUtil.isNullOrEmpty(themeDto.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<ThemeEntity> savedLocaleList = themeRepository.searchThemeByExactMatch(searchTheme, 
                    PageRequest.of(themeDto.getPage(), themeDto.getSize(), ThemeMapper.createSort(themeDto)));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<ThemeDto> themeDtoList = savedLocaleList.stream().map(e -> ThemeMapper.mapToThemeDtoList(e, themeDto.getLocale()))
                    .collect(Collectors.toList());
            
            if (CommonUtil.isNullOrEmpty(themeDtoList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(themeDto, org.canivora.enums.Domain.LOCALE.getDescription(),
                    themeDtoList, Domain.LOCALE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
        	e.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

	@Override
	@Transactional
	public RequestWrapperDTO<String, Object> deleteThemeByIdAndKey(String themeId, String key, 
			String locale, String footerid, String type) {
        try {

            ThemeEntity themeEntity = themeRepository.findById(themeId).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(themeEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            
            
            if (type.equalsIgnoreCase(ThemeFooterType.CATEGORY_CAROUSEL.toString()) ||
            		type.equalsIgnoreCase(ThemeFooterType.PRODUCT_CAROUSEL.toString())
                    || type.equalsIgnoreCase(ThemeFooterType.IMAGE_CAROUSEL.toString()))
            {
            	if (CommonUtil.isNullOrEmpty(key)) {
            	    List<ThemeFooterEntity> themeFooters = 
            	        themeFooterRepository.findByThemeThemeIdAndLocale(themeId, locale);
            	    
            	    if (!CommonUtil.isNullOrEmpty(themeFooters)) {
            	        themeFooters.forEach(footer -> {
            	            themeFooterValueRepository.deleteByFooterId(footer.getFooterId());
            	        });
            	    }
            	}

	            
	            if (!CommonUtil.isNullOrEmpty(key) && !CommonUtil.isNullOrEmpty(footerid)) {
	            	themeFooterValueRepository.deleteByFooterValueIdAndFooterId(key, footerid);
	            }
	            
	            if (CommonUtil.isNullOrEmpty(footerid)) {
	            	themeFooterRepository.deleteByLocaleAndThemeId(locale, themeId);
	            }
	            else if (CommonUtil.isNullOrEmpty(key)) {
	            	themeFooterRepository.deleteByLocaleAndThemeIdAndFooterId(locale, themeId, footerid);
	            }
            }
            else
            {
            	if (CommonUtil.isNullOrEmpty(footerid)) {
	            	themeFooterRepository.deleteByLocaleAndThemeId(locale, themeId);
	            }
	            else if (CommonUtil.isNullOrEmpty(key)) {
	            	themeFooterRepository.deleteByLocaleAndThemeIdAndFooterId(locale, themeId, footerid);
	            }
            }
            ThemeEntity savedEntity = themeRepository.findById(themeId).orElseThrow(RecordNotFoundException::new);
        return CommonRequestWrapperUtil.buildRequestWrapper(themeId, org.canivora.enums.Domain.THEME.getDescription(),
        		ThemeMapper.mapToThemeDto(savedEntity, locale, null), 
        		org.canivora.enums.Domain.THEME.getDescription(), Utils.getStatus(HttpStatus.OK,
                        MasterConstants.DELETED_THEME_SUCCESS_MSG));
    } 
    catch(DuplicateRecordException e)
    {
    	throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
    }
    catch (Exception e)
    {
    	e.printStackTrace();
        throw new RecordNotFoundException( Error.ERROR_NOT_EXIST.getDescription());
    }    
        
	}



	@Override
	public RequestWrapperDTO<String, String> uploadSliderImage(MultipartFile sliderImage) {
        try {
            String imagePath = null;
            
            if (!CommonUtil.isNullOrEmpty(sliderImage) && !sliderImage.isEmpty()){
                File sliderImageFile = ImageConverterUtils.convertMultiPartToFile(sliderImage);
				
                String fileName =null;
                fileName = bannerFolder+sliderImage.getOriginalFilename();
                
                ImageConverterUtils.uploadFileTos3bucket(fileName, sliderImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl =  endpointS3Url+fileName;
                imagePath = categoryImageFileUrl;
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(sliderImage.getOriginalFilename(), Domain.SLIDER.getDescription(),
            		imagePath, Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.UPLOAD_THEME_IMAGE_SUCCESS_MSG));

        }catch (RecordNotFoundException dre) {
        	dre.printStackTrace();
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        }catch (Exception e)
        {
        	e.printStackTrace();
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

}
