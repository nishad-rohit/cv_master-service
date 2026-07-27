package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.entity.SliderEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.SliderMapper;
import org.canivora.repository.SliderRepository;
import org.canivora.service.SliderService;
import org.canivora.utils.AmazonS3Config;
import org.canivora.utils.ImageConverterUtils;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.dto.SliderDto;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.*;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Log
@RequiredArgsConstructor
public class SliderServiceImpl implements SliderService {
    private final SliderRepository sliderRepository;
    private final AmazonS3Config amazonS3Config;
     @Value("${amazon.s3.properties.bucket-name}")
    private String bucketName;

    @Value("${amazon.s3.properties.slider-folder}")
    private String sliderFolder;

    @Value("${amazon.s3.properties.endpoint-url}")
    private String endpointS3Url;


    @Override
    public RequestWrapperDTO<SliderDto, SliderDto> addSlider(SliderDto sliderDto) {
        try {
            if (isSliderDTOInvalidToCreate(sliderDto)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), "Slider"),
                        Error.ERROR_CREATE.getCode());
            }
            List<SliderEntity> sliderEntity = sliderRepository.findByLocaleAndTitle(sliderDto.getLocale(), sliderDto.getTitle());
            if (!CommonUtil.isNullOrEmpty(sliderEntity)) {
                throw new DuplicateRecordException(MasterConstants.DUPLICATE_SLIDER_SUCCESS_MSG);
            }
            SliderEntity saveSliderEntity=sliderRepository.save(SliderMapper.mapToEntity(sliderDto));
            if (CommonUtil.isNullOrEmpty(saveSliderEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(sliderDto, Domain.SLIDER.getDescription(),
                    SliderMapper.mapToSliderDto(saveSliderEntity), Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.ADDED_SLIDER_SUCCESS_MSG));
         }catch(DuplicateRecordException e){
             throw new DuplicateRecordException(e.getMessage());
         } 
        catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
     }

    @Override
    public RequestWrapperDTO<String, Object> uploadSliderImage(String sliderId, MultipartFile sliderImage) {
        if (sliderImage.isEmpty() ) {

            return CommonRequestWrapperUtil.buildRequestWrapper(sliderId, Domain.SLIDER.getDescription(),
                    null, Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.BAD_REQUEST,
                            MasterConstants.FAILED_CODE_DESC));   }
          try {

            SliderEntity savedSliderEntity = sliderRepository.findById(sliderId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedSliderEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!sliderImage.isEmpty()){
                File categoryImageFile = ImageConverterUtils.convertMultiPartToFile(sliderImage);
                String fileName = sliderFolder+sliderId+"/"+sliderImage.getOriginalFilename();
                ImageConverterUtils.uploadFileTos3bucket(fileName, categoryImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl=  endpointS3Url+fileName;
                 savedSliderEntity.setBannerImagePath(categoryImageFileUrl);
                savedSliderEntity.setBannerImagePath(categoryImageFileUrl);
                 SliderEntity existSliderEntity =  sliderRepository.save(savedSliderEntity);
                if (CommonUtil.isNullOrEmpty(existSliderEntity)) {
                    throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
                }
            }
              return CommonRequestWrapperUtil.buildRequestWrapper(sliderId, Domain.SLIDER.getDescription(),
                      null, Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.OK,
                              MasterConstants.UPLOADED_SLIDER_SUCCESS_MSG));
        }catch (RecordNotFoundException dre) {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<SliderDto>> getAllSliders(String locale, String type) {
        try {
            List<SliderEntity> savedSliderList = sliderRepository.findAll();
            if (CommonUtil.isNullOrEmpty(savedSliderList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            boolean isWeb;
            if (type.equalsIgnoreCase("MOBILE")){
                isWeb=Boolean.FALSE;
            } else {
                isWeb = Boolean.TRUE;
            }
            if (!CommonUtil.isNullOrEmpty(locale)){
                List<SliderEntity> savedSliderWithLocaleList = sliderRepository.findByLocale(locale);

                return CommonRequestWrapperUtil.buildRequestWrapper(
                        locale,
                        Domain.SLIDER.getDescription(),
                        savedSliderWithLocaleList.stream()
                                .filter(sliderDto -> sliderDto.getLocale().equalsIgnoreCase(locale) &&
                                        sliderDto.getExpireDate() != null &&
                                        (sliderDto.getExpireDate().isAfter(LocalDateTime.now()) ||
                                                sliderDto.getExpireDate().isEqual(LocalDateTime.now())) &&
                                !CommonUtil.isNullOrEmpty(type) && sliderDto.getIsWeb().equals(isWeb))
                                .map(SliderMapper::mapToSliderDto)
                                .collect(Collectors.toList()),
                        Domain.SLIDER.getDescription(),
                        Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(locale, Domain.SLIDER.getDescription(),
                    savedSliderList.stream()
                             .map(SliderMapper::mapToSliderDto).collect(Collectors.toList()), Domain.SLIDER.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

        } catch (Exception e)
            {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
    }

    @Override
    public RequestWrapperDTO<Object, List<SliderDto>> sliderPagination(Integer page, Integer size, String locale) {
        try {
            if (CommonUtil.isNullOrEmpty(locale)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<SliderEntity> savedSliderList = sliderRepository.findByLocale(locale,
                    Utils.getPageRequest(page, size, MasterConstants.CREATED_DATE));
            if (CommonUtil.isNullOrEmpty(savedSliderList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedSliderList);
            if (!CommonUtil.isNullOrEmpty(locale)){
                return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.SLIDER.getDescription(),
                        savedSliderList.stream().map(SliderMapper::mapToSliderDto)
                                .filter(sliderDto -> sliderDto.getLocale().equalsIgnoreCase(locale))
                                .collect(Collectors.toList()), Domain.SLIDER.getDescription(),
                        Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
            }

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.SLIDER.getDescription(),
                    savedSliderList.stream()
                            .map(SliderMapper::mapToSliderDto).collect(Collectors.toList()), Domain.SLIDER.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);

        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, SliderDto> getSliderById(String sliderId) {
        try {
            if (StringUtils.isBlank(sliderId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            SliderEntity savedSliderEntity = sliderRepository.findById(sliderId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedSliderEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(sliderId, Domain.SLIDER.getDescription(),
                    SliderMapper.mapToSliderDto(savedSliderEntity), Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));

         } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<SliderDto, SliderDto> updateSlider(SliderDto sliderDto) {
        if (StringUtils.isBlank(sliderDto.getSliderId())) {
            throw new RecordNotFoundException();
        }
        try {
            SliderEntity savedSliderEntity = sliderRepository.findById(sliderDto.getSliderId()).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
          if (!CommonUtil.isNullOrEmpty(sliderDto.getTitle())){
              savedSliderEntity.setTitle(sliderDto.getTitle());
            }
            if (!CommonUtil.isNullOrEmpty(sliderDto.getContent())){
                savedSliderEntity.setContent(sliderDto.getContent());
            }
            if (!CommonUtil.isNullOrEmpty(sliderDto.getExpireDate())){
                savedSliderEntity.setExpireDate(sliderDto.getExpireDate());
            }
            if (!CommonUtil.isNullOrEmpty(sliderDto.getLocale())){
                savedSliderEntity.setLocale(sliderDto.getLocale());
            }
            if (!CommonUtil.isNullOrEmpty(sliderDto.getSortOrder())){
                savedSliderEntity.setSortOrder(sliderDto.getSortOrder());
            }
            savedSliderEntity.setIsWeb(sliderDto.getIsWeb());
            savedSliderEntity.setUrl(sliderDto.getUrl());
            savedSliderEntity.setBackgroundColor(sliderDto.getBackgroundColor());
            savedSliderEntity.setShortTitle(sliderDto.getShortTitle());
            savedSliderEntity.setExpireDate(sliderDto.getExpireDate());

            SliderEntity saveSlider=sliderRepository.save(savedSliderEntity);
            if (CommonUtil.isNullOrEmpty(saveSlider)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CITY.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(sliderDto, Domain.SLIDER.getDescription(),
                    SliderMapper.mapToSliderDto(savedSliderEntity), Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.UPDATED_SLIDER_SUCCESS_MSG));

         }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        } catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteSliderById(String sliderId) {
        try {
            if (StringUtils.isBlank(sliderId) ) {
                throw new NoRecordsFoundException();
            }
            SliderEntity savedSliderEntity = sliderRepository.findById(sliderId).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(savedSliderEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(savedSliderEntity.getBannerImagePath())){
                amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, savedSliderEntity.getBannerImagePath().
                        substring(endpointS3Url.length()));
            }
             sliderRepository.deleteById(sliderId);
             return CommonRequestWrapperUtil.buildRequestWrapper(sliderId, Domain.SLIDER.getDescription(),
                   null, Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.DELETED_SLIDER_SUCCESS_MSG));

        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<SliderDto>> searchSlider(SliderDto sliderDto, String sliderQuery,
    		Integer page, Integer size, String locale) {
        try {
            if (CommonUtil.isNullOrEmpty(sliderQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<SliderEntity> savedSliderList = sliderRepository.searchSlider(sliderQuery, locale,
            		PageRequest.of(page, size, SliderMapper.createSort(sliderDto)));
            if (CommonUtil.isNullOrEmpty(savedSliderList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedSliderList);
           // ChannelDto channelDto= channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
            return CommonRequestWrapperUtil.buildRequestWrapper(sliderQuery, Domain.SLIDER.getDescription(), savedSliderList.stream()
            		.map(SliderMapper::mapToSliderDto)
                            .filter(obj -> true)
                    .collect(Collectors.toList()), Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.OK,
                    MasterConstants.SUCCESS), pageDetails);
        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<SliderDto, List<SliderDto>> sortSlider(SliderDto sliderDto, int page, int size, String locales) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<SliderEntity> savedLocaleList = sliderRepository.findByLocale(locales,
                    PageRequest.of(page, size, SliderMapper.createSort(sliderDto)));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            List<SliderDto> sliderDtos = savedLocaleList.stream()
                    .map(SliderMapper::mapToSliderDto)
                    .filter(sliderDto1 -> sliderDto1.getLocale().equalsIgnoreCase(locales))
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(sliderDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(sliderDto, Domain.SLIDER.getDescription(),
                    sliderDtos, Domain.SLIDER.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    private boolean isSliderDTOInvalidToCreate(SliderDto sliderDto) {
        return sliderDto == null || CommonUtil.isNullOrEmpty(sliderDto.getTitle()) || CommonUtil.isNullOrEmpty(sliderDto.getContent());
    }

}
