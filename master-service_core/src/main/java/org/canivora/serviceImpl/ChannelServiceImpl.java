package org.canivora.serviceImpl;

import com.amazonaws.services.s3.model.PutObjectRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.entity.ChannelEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.NoRecordsFoundException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.ChannelMapper;
import org.canivora.repository.ChannelRepository;
import org.canivora.repository.CurrencyRepository;
import org.canivora.repository.InventorySourcesRepository;
import org.canivora.repository.LocaleRepository;
import org.canivora.service.ChannelService;
import org.canivora.utils.AmazonS3Config;
import org.canivora.utils.Utils;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.ChannelDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
public class ChannelServiceImpl implements ChannelService {
    private final ChannelRepository channelRepository;
    private final AmazonS3Config amazonS3Config;
    private final LocaleRepository localeRepository;
    private final InventorySourcesRepository inventorySourcesRepository;
    private final CurrencyRepository currencyRepository;

    @Value("${amazon.s3.properties.bucket-name}")
    private String bucketName;

    @Value("${amazon.s3.properties.channel-folder}")
    private String channelFolder;

    @Value("${amazon.s3.properties.endpoint-url}")
    private String endpointS3Url;


    @Override
    public RequestWrapperDTO<ChannelDto, ChannelDto> addChannel(ChannelDto channelDto) {
        try {
            if (isChannelDtoInvalidToCreate(channelDto)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.CHANNEL),
                        Error.ERROR_CREATE.getCode());
            }
            Optional<ChannelEntity> channelCode=channelRepository.findByCodeIgnoreCase(channelDto.getCode());
            if (channelCode.isPresent()){
                throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
            }
            ChannelEntity saveChannelEntity=channelRepository.save(ChannelMapper.mapToEntity(channelDto, localeRepository,
                    currencyRepository, inventorySourcesRepository));
            if (CommonUtil.isNullOrEmpty(saveChannelEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(channelDto, Domain.CHANNEL.getDescription(),
                    ChannelMapper.mapToDto(saveChannelEntity), Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.ADDED_CHANNEL_SUCCESS_MSG));
        }catch(DuplicateRecordException e){
            throw new DuplicateRecordException(Error.ERROR_DUPLICATE_REQUEST.getDescription());
        } catch (Exception ex) {
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }
    }

    private boolean isChannelDtoInvalidToCreate(ChannelDto channelDto) {
        return channelDto == null || CommonUtil.isNullOrEmpty(channelDto.getCode()) || CommonUtil.isNullOrEmpty(channelDto.getName())
                || CommonUtil.isNullOrEmpty(channelDto.getBaseCurrencyId()) || CommonUtil.isNullOrEmpty(channelDto.getInventorySourceId());
    }

    @Override
    public RequestWrapperDTO<String, ChannelDto> getChannelById(String channelId) {
        try {
            if (StringUtils.isBlank(channelId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            ChannelEntity savedChannel = channelRepository.findById(channelId).orElseThrow(() -> new
                    CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedChannel)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(channelId, Domain.CHANNEL.getDescription(),
                    ChannelMapper.mapToDto(savedChannel), Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<ChannelDto, ChannelDto> updateChannel(ChannelDto channelDto) {
        try {
            ChannelEntity channelEntity=channelRepository.findById(channelDto.getChannelId()).orElseThrow(RecordNotFoundException::new);
            if (CommonUtil.isNullOrEmpty(channelEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            ChannelEntity saveChannelEntity=channelRepository.save(ChannelMapper.compareToEntity(channelEntity, channelDto,
                    localeRepository, currencyRepository, inventorySourcesRepository));
            if (CommonUtil.isNullOrEmpty(saveChannelEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CHANNEL.getDescription(),
                    ChannelMapper.mapToDto(saveChannelEntity), Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.UPDATED_CHANNEL_SUCCESS_MSG));
        } catch (Exception ex) {
        	ex.printStackTrace();
            if (ex.getCause() instanceof ConstraintViolationException &&
                    StringUtils.startsWithIgnoreCase(((ConstraintViolationException) ex.getCause()).getConstraintName(), "uk_")) {
                throw new DuplicateRecordException(MasterConstants.NAME + " " + MasterConstants.CODE);
            }
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<ChannelDto>> getAllChannel() {
        try {
            List<ChannelEntity> channelEntityList = channelRepository.findAll();
            if (CommonUtil.isNullOrEmpty(channelEntityList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<ChannelDto> channelDtos= channelEntityList.stream().map(ChannelMapper::mapToDto).collect(Collectors.toList());
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CHANNEL.getDescription(),
                    channelDtos, Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteChannel(String channelId) {
        try {
            if (StringUtils.isBlank(channelId) ) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            ChannelEntity savedChannel = channelRepository.findById(channelId).orElseThrow(() ->
                    new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));

            if (CommonUtil.isNullOrEmpty(savedChannel)) {
                throw new CustomGlobalException(String.format(Error.ERROR_NO_RECORD.getDescription(), Domain.CHANNEL),
                        Error.ERROR_NO_RECORD.getCode());
            }
            channelRepository.deleteById(channelId);
             return CommonRequestWrapperUtil.buildRequestWrapper(channelId, Domain.CHANNEL.getDescription(),
                    null, Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_CHANNEL_SUCCESS_MSG));
        } catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> uploadChannelLogo(String channelId, MultipartFile localeImage, MultipartFile faviconImage) {
        try {
            ChannelEntity savedSliderEntity = channelRepository.findById(channelId).orElseThrow(() -> new
                    CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(savedSliderEntity)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!localeImage.isEmpty()) {
                File categoryImageFile = convertMultiPartToFile(localeImage);
                String fileName = channelFolder + channelId + "/logo/" + localeImage.getOriginalFilename();
                uploadFileTos3bucket(fileName, categoryImageFile);
                String categoryImageFileUrl = endpointS3Url + fileName;
                if (!CommonUtil.isNullOrEmpty(categoryImageFileUrl)) {
                    savedSliderEntity.setLogo(categoryImageFileUrl);
                }
            }
                if (!faviconImage.isEmpty()){
                    File faviconImageFile = convertMultiPartToFile(faviconImage);
                    String fileFaviconName =channelFolder+channelId+"/favicon/"+faviconImage.getOriginalFilename();
                    uploadFileTos3bucket(fileFaviconName, faviconImageFile);
                    String faviconImageFileUrl=  endpointS3Url+fileFaviconName;
                    if (!CommonUtil.isNullOrEmpty(faviconImageFileUrl)){
                        savedSliderEntity.setFavicon(faviconImageFileUrl);
                    }
                }
                ChannelEntity existChannelEntity =  channelRepository.save(savedSliderEntity);
                if (CommonUtil.isNullOrEmpty(existChannelEntity)) {
                    throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
                }
            return CommonRequestWrapperUtil.buildRequestWrapper(channelId, Domain.CHANNEL.getDescription(),
                    null, Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.UPLOAD_CHANNEL_LOGO_FAVICON_IMAGE_SUCCESS_MSG));
         }catch (RecordNotFoundException dre) {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        } catch (Exception ex)
        {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteChannelFaviconOrLogo(String channelId, Boolean isLogoImage) {
        try {
            if (StringUtils.isBlank(channelId) ) {
                throw new CustomGlobalException(MasterConstants.FAILED_CODE, MasterConstants.DELETED_CHANNEL_IMAGE_FAILED_MSG);
            }
            ChannelEntity channelEntity = channelRepository.findById(channelId).orElseThrow(() -> new
                    CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
           if (!CommonUtil.isNullOrEmpty(channelEntity)) {
               if (isLogoImage) {
                   if (!CommonUtil.isNullOrEmpty(channelEntity.getLogo())) {
                       String subString = channelEntity.getLogo().substring(endpointS3Url.length());
                       amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, subString);
                       channelEntity.setLogo("");
                   }
               } else {
                   if (!CommonUtil.isNullOrEmpty(channelEntity.getFavicon())) {
                       String categoryIconPath = channelEntity.getFavicon().substring(endpointS3Url.length());
                       amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, categoryIconPath);
                       channelEntity.setFavicon("");
                   }
               }
           }
            ChannelEntity savedChannelEntity =channelRepository.save(channelEntity);
            if (CommonUtil.isNullOrEmpty(savedChannelEntity)) {
                throw new CustomGlobalException(MasterConstants.FAILED_CODE, MasterConstants.DELETED_CHANNEL_IMAGE_FAILED_MSG);
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(channelId, Domain.CHANNEL.getDescription(),
                    null, Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_CHANNEL_IMAGE_SUCCESS_MSG));
        } catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, ChannelDto> getDefaultChannel() {
        try {
            Optional<ChannelEntity> channelEntity=channelRepository.findByCodeIgnoreCase("Default");
            if (channelEntity.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CHANNEL.getDescription(),
                    ChannelMapper.mapToDto(channelEntity.get()), Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<ChannelDto>> searchChannel(String channelQuery, ChannelDto channelDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(channelQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<ChannelEntity> channelEntityList= channelRepository.searchChannel(channelQuery,
            		PageRequest.of(channelDto.getPage(), channelDto.getSize(), ChannelMapper.createSort(channelDto)));
            if (CommonUtil.isNullOrEmpty(channelEntityList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(channelEntityList);

            return CommonRequestWrapperUtil.buildRequestWrapper(channelQuery, Domain.CHANNEL.getDescription(),
                    channelEntityList.stream().map(ChannelMapper::mapToDto).collect(Collectors.toList()), Domain.CHANNEL.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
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
    public RequestWrapperDTO<Object, List<ChannelDto>> getAllChannelInPagination(Integer page, Integer size) {
        try {
            Page<ChannelEntity> channelEntityList= channelRepository.findAll(Utils.getPageRequest(page, size, MasterConstants.CHANNEL_ID));
            if (CommonUtil.isNullOrEmpty(channelEntityList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(channelEntityList);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CHANNEL.getDescription(),
                    channelEntityList.stream().map(ChannelMapper::mapToDto).collect(Collectors.toList()),
                    Domain.CHANNEL.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<ChannelDto, List<ChannelDto>> sortChannel(ChannelDto channelDto) {
        try {
            if (CommonUtil.isNullOrEmpty(channelDto.getPage()) || CommonUtil.isNullOrEmpty(channelDto.getSize())) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<ChannelEntity> taxRates = channelRepository.findAll(
                    PageRequest.of(channelDto.getPage(), channelDto.getSize(), ChannelMapper.createSort(channelDto)));
            if (taxRates.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<ChannelDto> localeList = taxRates.stream()
                    .map(ChannelMapper::mapToDto)
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(localeList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(taxRates);
            return CommonRequestWrapperUtil.buildRequestWrapper(channelDto, Domain.CHANNEL.getDescription(),
                    localeList, Domain.CHANNEL.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    private File convertMultiPartToFile(MultipartFile file) throws IOException {
        if (file.isEmpty()){
            throw new NoRecordsFoundException();
        }
        File convFile = new File(Objects.requireNonNull(file.getOriginalFilename()));
        FileOutputStream fos = new FileOutputStream(convFile);
        fos.write(file.getBytes());
        fos.close();
        return convFile;
    }
    private void uploadFileTos3bucket(String fileName, File file) {
            if (!file.isFile()){
                throw new NoRecordsFoundException();
            }
            amazonS3Config.getAmazonS3Instance().putObject(new PutObjectRequest(bucketName, fileName, file));
    }
}
