package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.entity.ChannelEntity;
import org.canivora.entity.LocaleEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.enums.LocaleDirection;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.LocaleMapper;
import org.canivora.repository.ChannelRepository;
import org.canivora.repository.LocaleRepository;
import org.canivora.service.LocaleService;
import org.canivora.utils.AmazonS3Config;
import org.canivora.utils.ImageConverterUtils;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.LocaleDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.SequencePrefix;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class LocaleServiceImpl implements LocaleService {
    private final LocaleRepository localeRepository;
     private final AmazonS3Config amazonS3Config;
     private final ChannelRepository channelRepository;

    @Value("${amazon.s3.properties.bucket-name}")
    private String bucketName;

    @Value("${amazon.s3.properties.locale-folder}")
    private String localeFolder;

    @Value("${amazon.s3.properties.endpoint-url}")
    private String endpointS3Url;

     @Override
    public RequestWrapperDTO<LocaleDto, LocaleDto> addLocale(String localeDtoString, MultipartFile localeImage) {
        try {
        	
        	 ObjectMapper objectMapper = new ObjectMapper();
        	 LocaleDto localeDto = objectMapper.readValue(localeDtoString, LocaleDto.class);
            if (isLocaleDTOInvalidToCreate(localeDto)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.CHANNEL.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            if (localeDto.getCode().equalsIgnoreCase(localeDto.getName())) {
                throw new CustomGlobalException(Error.ERROR_CODE_AND_NAME.getCode(), Error.ERROR_CODE_AND_NAME.getDescription(),
                        HttpStatus.OK);
            }
            if ("Add".equalsIgnoreCase(localeDto.getMethodType()))
            {
	            List<LocaleEntity> localeEntity = localeRepository.findByCodeAndIsDeleted(localeDto.getCode(), Boolean.FALSE);
	            if (!CommonUtil.isNullOrEmpty(localeEntity)) {
	                throw new DuplicateRecordException(MasterConstants.DUPLICATE_LOCALE_IN_REQUEST);
	            }
	
	            List<LocaleEntity> localeNameEntity = localeRepository.findByNameAndIsDeleted(localeDto.getName(), Boolean.FALSE);
	            if (!CommonUtil.isNullOrEmpty(localeNameEntity)) {
	                throw new DuplicateRecordException(MasterConstants.DUPLICATE_LOCALE_IN_REQUEST);
	            }
            }
           /* String regex = "^[A-Za-z]*";
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(localeDto.getName());
            if (!matcher.matches())
               {
                   throw new CustomGlobalException(Error.ERROR_INVALID_NAME.getCode(),  
                           String.format(Error.ERROR_INVALID_NAME.getDescription(), localeDto.getName()), HttpStatus.OK);
               }*/
            LocaleEntity savedlocaleEntity = null;
            LocaleEntity savedSliderEntity = null;
            if (CommonUtil.isNullOrEmpty(localeDto.getLocaleId()))
            {
            	savedlocaleEntity = localeRepository.save(LocaleMapper.mapToLocaleEntity(localeDto));
            	savedSliderEntity = localeRepository.findById(savedlocaleEntity.getLocaleId()).orElseThrow(() ->
                new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            	
            	if (CommonUtil.isNullOrEmpty(savedlocaleEntity)) {
                    throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.CHANNEL.getDescription()),
                            Error.ERROR_CREATE.getCode());
                }
            }
             
		    if (!CommonUtil.isNullOrEmpty(localeImage)){
		    	File categoryImageFile = ImageConverterUtils.convertMultiPartToFile(localeImage);
		      //  String fileName =localeFolder+localeId+"/"+localeImage.getOriginalFilename();
		        String fileName = localeFolder.concat("Add".equalsIgnoreCase(localeDto.getMethodType())
		        		?savedlocaleEntity.getLocaleId():localeDto.getLocaleId())
		        		.concat("/").concat(Objects.requireNonNull(localeImage.getOriginalFilename()));
		        ImageConverterUtils.uploadFileTos3bucket(fileName, categoryImageFile, bucketName, amazonS3Config);
		        String categoryImageFileUrl=  endpointS3Url.concat(fileName);
		        localeDto.setLocaleImage(categoryImageFileUrl);
		        localeRepository.updateLocale(localeDto.getName(), 
		        		localeDto.getDirection().toString(), localeDto.getLocaleImage(), localeDto.getCode(),
		        		CommonUtil.isNullOrEmpty(localeDto.getLocaleId())?savedSliderEntity.getLocaleId():localeDto.getLocaleId());
		    }
		    if (!CommonUtil.isNullOrEmpty(localeDto.getLocaleId()) && "Add".equalsIgnoreCase(localeDto.getMethodType()))
            {
            	savedSliderEntity = LocaleMapper.mapToLocaleEntity(localeDto);
            	LocaleEntity existSliderEntity =  localeRepository.save(savedSliderEntity);
            	 if (CommonUtil.isNullOrEmpty(existSliderEntity)) {
 		            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
 		        }
            }
		    if ("Update".equalsIgnoreCase(localeDto.getMethodType()))
            {	
		    	savedSliderEntity = localeRepository.findById(localeDto.getLocaleId()).orElseThrow(() ->
                new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
		    	
		    	localeRepository.updateLocale(localeDto.getName(), 
            			localeDto.getDirection().toString(), 
            			localeDto.getLocaleImage()!=null?localeDto.getLocaleImage():savedSliderEntity.getLocaleImage(), localeDto.getCode(),
            			localeDto.getLocaleId());
		    	savedSliderEntity = localeRepository.findById(localeDto.getLocaleId()).orElseThrow(() ->
                new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
           	
            }
		    if (CommonUtil.isNullOrEmpty(savedSliderEntity)) {
		        throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
		    }
		    
            
             return CommonRequestWrapperUtil.buildRequestWrapper(localeDto, Domain.LOCALE.getDescription(),
                    LocaleMapper.mapToLocaleDto("Add".equalsIgnoreCase(localeDto.getMethodType())?savedlocaleEntity:savedSliderEntity), 
                    Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK,
                    		"Add".equalsIgnoreCase(localeDto.getMethodType())
                    		?MasterConstants.LOCALE_SUCCESS_MSG:MasterConstants.UPDATE_LOCALE_SUCCESS_MSG));
        }catch(DuplicateRecordException e){
            throw new DuplicateRecordException(MasterConstants.DUPLICATE_LOCALE_IN_REQUEST);
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<LocaleDto>> getAllLocale() {
        try {
            List<LocaleEntity> savedLocaleList = localeRepository.findByIsDeleted(Boolean.FALSE, Sort.by(Sort.Direction.ASC, "name"));

            if (CommonUtil.isNullOrEmpty(savedLocaleList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.LOCALE.getDescription(),
                    savedLocaleList.stream().map(LocaleMapper::mapToLocaleDto).collect(Collectors.toList()), 
                     Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }
    @Override
    public RequestWrapperDTO<Object, List<LocaleDto>> getAllLocalePagination(Integer page, Integer size) {
        try {
            Page<LocaleEntity> savedLocaleList = localeRepository.findByIsDeleted(Boolean.FALSE,
                                                                                  Utils.getPageRequest(page, size, MasterConstants.CREATED_AT));
            if (CommonUtil.isNullOrEmpty(savedLocaleList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.LOCALE.getDescription(),
                    savedLocaleList.stream().filter(localeEntity -> localeEntity.getIsDeleted().
                            equals(Boolean.FALSE)).map(LocaleMapper::mapToLocaleDto).collect(Collectors.toList()), 
                    Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
         } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<LocaleDto>> getLocaleList() {
        try {
            List<LocaleEntity> savedLocaleList = localeRepository.findByIsDeleted(Boolean.FALSE);
            if (CommonUtil.isNullOrEmpty(savedLocaleList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.LOCALE.getDescription(),
                    savedLocaleList.stream().map(LocaleMapper::mapToLocaleDto)
                            .sorted(Comparator.comparing(LocaleDto::getLocaleId).reversed()).collect(Collectors.toList()),
                    Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> uploadLocaleImage(String localeId, MultipartFile localeImage) {
        if (localeImage.isEmpty() ) {
            return CommonRequestWrapperUtil.buildRequestWrapper(localeId, Domain.SLIDER.getDescription(),
                    null, Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.BAD_REQUEST,
                            MasterConstants.FAILED_CODE_DESC));   }
        try {
            LocaleEntity savedSliderEntity = localeRepository.findById(localeId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedSliderEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!localeImage.isEmpty()){
                File categoryImageFile = ImageConverterUtils.convertMultiPartToFile(localeImage);
              //  String fileName =localeFolder+localeId+"/"+localeImage.getOriginalFilename();
                String fileName = localeFolder.concat(localeId).concat("/").concat(Objects.requireNonNull(localeImage.getOriginalFilename()));
                ImageConverterUtils.uploadFileTos3bucket(fileName, categoryImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl=  endpointS3Url.concat(fileName);
                savedSliderEntity.setLocaleImage(categoryImageFileUrl);
                 LocaleEntity existSliderEntity =  localeRepository.save(savedSliderEntity);
                if (CommonUtil.isNullOrEmpty(existSliderEntity)) {
                    throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
                }
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(localeId, Domain.SLIDER.getDescription(),
                    null, Domain.SLIDER.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.UPLOADED_LOCALE_SUCCESS_MSG));
        }catch (RecordNotFoundException dre) {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<LocaleDto>> searchLocale(String localeQuery, LocaleDto localeDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(localeQuery)) {
                 throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<LocaleEntity>  savedLocaleList= localeRepository.searchLocale(localeQuery,
            		PageRequest.of(page, size, LocaleMapper.createSort(localeDto)));
            if (CommonUtil.isNullOrEmpty(savedLocaleList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);

            return CommonRequestWrapperUtil.buildRequestWrapper(localeQuery, Domain.LOCALE.getDescription(),
                    savedLocaleList.stream().map(LocaleMapper::mapToLocaleDto)
                    .collect(Collectors.toList()),
                    Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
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
    public RequestWrapperDTO<String, Object> deleteLocaleLogo(String localeId) {
        try {
            LocaleEntity savedSliderEntity = localeRepository.findById(localeId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedSliderEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, savedSliderEntity.getLocaleImage().
                    substring(endpointS3Url.length()));
             savedSliderEntity.setLocaleImage("");
            localeRepository.save(savedSliderEntity);
            return CommonRequestWrapperUtil.buildRequestWrapper(localeId, Domain.LOCALE.getDescription(),
                    null, Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.DELETE_LOCALE_IMAGE_SUCCESS_MSG));
        } catch (Exception e)
        {
            throw new RecordNotFoundException( Error.ERROR_NOT_EXIST.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<LocaleDto, List<LocaleDto>> sortLocale(LocaleDto localeDto) {
        try {
            if (CommonUtil.isNullOrEmpty(localeDto.getPage()) || CommonUtil.isNullOrEmpty(localeDto.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<LocaleEntity> savedLocaleList = localeRepository.findByIsDeleted(Boolean.FALSE,
                    PageRequest.of(localeDto.getPage(), localeDto.getSize(), LocaleMapper.createSort(localeDto)));
            if (savedLocaleList.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<LocaleDto> localeDtoList = savedLocaleList.stream().map(LocaleMapper::mapToLocaleDto)
                    .collect(Collectors.toList());
            
            if (CommonUtil.isNullOrEmpty(localeDtoList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(savedLocaleList);
            return CommonRequestWrapperUtil.buildRequestWrapper(localeDto, Domain.LOCALE.getDescription(),
                    localeDtoList, Domain.LOCALE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

	@Override
    public RequestWrapperDTO<Object, LocaleDto> getLocaleById(String localeId) {
        try {
            if (StringUtils.isBlank(localeId) && isLocaleIdValid(localeId)) {
                throw new RecordNotFoundException();
            }
           LocaleEntity savedLocaleList = localeRepository.findById(localeId).orElseThrow(() ->
                   new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedLocaleList)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CHANNEL.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(localeId, Domain.LOCALE.getDescription(),
                    LocaleMapper.mapToLocaleDto(savedLocaleList), Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }


    @Override
    public RequestWrapperDTO<LocaleDto, LocaleDto> updateLocale(LocaleDto localeDto) {
        try {
            if (StringUtils.isBlank(localeDto.getLocaleId()) && isLocaleIdValid(localeDto.getLocaleId())) {
                throw new RecordNotFoundException();
            }
            LocaleEntity localeEntityId = localeRepository.findById(localeDto.getLocaleId()).orElseThrow(() -> new
                    CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            List<LocaleEntity> localeEntity = localeRepository.findByCodeAndIsDeleted(localeDto.getCode(), Boolean.FALSE);
            List<LocaleEntity> localeNameEntity = localeRepository.findByNameAndIsDeleted(localeDto.getName(), Boolean.FALSE);
            boolean checkName=localeNameEntity.stream().
                    anyMatch(localeEntity1 -> localeEntity1.getName().equals(localeDto.getName())
                            && !localeEntity1.getLocaleId().equals(localeDto.getLocaleId()));
            if ( localeEntity.size()>1 || checkName )  {
                throw new DuplicateRecordException(MasterConstants.DUPLICATE_LOCALE_IN_REQUEST);
            }

            localeEntityId.setName(localeDto.getName());
            if (localeDto.getDirection().equals(LocaleDirection.LTR)){
                localeEntityId.setDirection(LocaleDirection.LTR);
            }
            if (localeDto.getDirection().equals(LocaleDirection.RTL)){
                localeEntityId.setDirection(LocaleDirection.RTL);
            }
            LocaleEntity savedLocale=localeRepository.save(localeEntityId);
            if (CommonUtil.isNullOrEmpty(savedLocale)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CHANNEL.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(localeDto, Domain.LOCALE.getDescription(),
                    LocaleMapper.mapToLocaleDto(savedLocale), Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.UPDATE_LOCALE_SUCCESS_MSG));
        }catch (DuplicateRecordException e){
            throw new DuplicateRecordException(MasterConstants.DUPLICATE_LOCALE_IN_REQUEST);
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteLocaleById(String localeId) {
        try {
            if (isLocaleIdValid(localeId)) {
                throw new RecordNotFoundException();
            }
            LocaleEntity savedLocaleList = localeRepository.findById(localeId).orElseThrow(() -> new
                    CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            if (CommonUtil.isNullOrEmpty(savedLocaleList)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CHANNEL.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }

            List<ChannelEntity> channelEntity=channelRepository.findAll();
            if (!CommonUtil.isNullOrEmpty(channelEntity)){
                ChannelEntity savedLocaleInChannel=   savedLocaleList.getChannel().stream().filter(channelEntity1 ->
                        channelEntity1.getLocale().stream().anyMatch(localeEntity -> localeEntity.getCode()
                                .equalsIgnoreCase(savedLocaleList.getCode()))).findFirst().orElse(null);
                if (!CommonUtil.isNullOrEmpty(savedLocaleInChannel)){
                    throw new CustomGlobalException(String.format(Error.ERROR_INVALID_LOCALE.getDescription(), Domain.LOCALE.getDescription()),
                            Error.ERROR_INVALID_LOCALE.getCode());
                }
            }
            savedLocaleList.setIsDeleted(Boolean.TRUE);
            LocaleEntity savedLocale=  localeRepository.save(savedLocaleList);
            if (CommonUtil.isNullOrEmpty(savedLocale)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CHANNEL.getDescription()),
                        Error.ERROR_NO_RECORD.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(localeId, Domain.LOCALE.getDescription(),
                   null, Domain.LOCALE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.DELETE_LOCALE_SUCCESS_MSG));
         } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(String.format(Error.ERROR_INVALID_LOCALE.getDescription(), Domain.LOCALE.getDescription()),
                    Error.ERROR_INVALID_LOCALE.getCode());

        }
    }

    private boolean isLocaleDTOInvalidToCreate(LocaleDto localeDto) {
        return localeDto == null || CommonUtil.isNullOrEmpty(localeDto.getCode()) || CommonUtil.isNullOrEmpty(localeDto.getName()) || 
                CommonUtil.isNullOrEmpty(localeDto.getDirection());
    }

    private boolean isLocaleIdValid(String localeId) {
        return !StringUtils.contains(localeId, SequencePrefix.LCL.toString());
    }
}
