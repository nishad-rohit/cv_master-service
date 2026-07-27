package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.AdminConfigDesignDto;
import org.canivora.entity.AdminConfigurationDesignEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.AdminConfigMapper;
import org.canivora.repository.AdminConfigurationDesignRepository;
import org.canivora.service.AdminConfigurationDesignService;
import org.canivora.utils.AmazonS3Config;
import org.canivora.utils.ImageConverterUtils;
import org.canivora.utils.Utils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.enums.Status;
import org.canivora.exception.CustomGlobalException;
import org.canivora.utils.*;

import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminConfigurationDesignServiceImpl implements AdminConfigurationDesignService {
    private final AdminConfigurationDesignRepository adminConfigurationDesignRepository;
    private final AmazonS3Config amazonS3Config;

    @Value("${amazon.s3.properties.bucket-name}")
    private String bucketName;

    @Value("${amazon.s3.properties.banner-folder}")
    private String bannerFolder;

    @Value("${amazon.s3.properties.logo-folder}")
    private String logoFolder;
    @Value("${amazon.s3.properties.endpoint-url}")
    private String endpointS3Url;


    @Override
    public RequestWrapperDTO<AdminConfigDesignDto, AdminConfigDesignDto> saveAdminConfig() {
        try {
            List<AdminConfigurationDesignEntity> savedAdminDesignList =  adminConfigurationDesignRepository.findAll();
            if (!CommonUtil.isNullOrEmpty(savedAdminDesignList)) {
                 return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                        null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.NOT_ACCEPTABLE,
                                 MasterConstants.ADDED_ADMIN_FAILED_MSG));
            }

            AdminConfigurationDesignEntity adminConfigurationDesignEntity=new AdminConfigurationDesignEntity();
        adminConfigurationDesignEntity.setStatus(Status.ACTIVE);
        AdminConfigurationDesignEntity savedAdminDesign =  adminConfigurationDesignRepository.save(adminConfigurationDesignEntity);
        if (CommonUtil.isNullOrEmpty(savedAdminDesign)) {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }

        AdminConfigDesignDto adminConfigDesignDto=new AdminConfigDesignDto();
        adminConfigDesignDto.setStatus(savedAdminDesign.getStatus());
        adminConfigDesignDto.setAdminDesignId(savedAdminDesign.getAdminDesignId());
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                    adminConfigDesignDto, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.ADDED_ADMIN_SUCCESS_MSG));
        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<AdminConfigDesignDto>> findAdminConfig() {
        try {

            List<AdminConfigurationDesignEntity> existAdminDesign = adminConfigurationDesignRepository.findAll();
            if (CommonUtil.isNullOrEmpty(existAdminDesign)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<AdminConfigDesignDto> adminConfigDesignDtos = existAdminDesign.stream().map( adminDesign ->{
                AdminConfigDesignDto adminConfigDesignDto=new AdminConfigDesignDto();
                adminConfigDesignDto.setStatus(adminDesign.getStatus());
                adminConfigDesignDto.setAdminDesignId(adminDesign.getAdminDesignId());
                adminConfigDesignDto.setLogo(adminDesign.getLogo());
                adminConfigDesignDto.setFavicon(adminDesign.getBanner());
                adminConfigDesignDto.setLoginLogo(adminDesign.getLoginLogo());
                return adminConfigDesignDto;
            }).collect(Collectors.toList());
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                    adminConfigDesignDtos, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
         }catch (RecordNotFoundException e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<AdminConfigDesignDto, AdminConfigDesignDto> saveAdminConfigDetails(AdminConfigDesignDto savedAdminDesign) {
        try {

            AdminConfigurationDesignEntity savedAdminDesignEntity =  adminConfigurationDesignRepository
                    .save(AdminConfigMapper.mapToEntity(savedAdminDesign));
            if (CommonUtil.isNullOrEmpty(savedAdminDesignEntity)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                    AdminConfigMapper.mapToDto(savedAdminDesignEntity), Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.ADDED_ADMIN_SUCCESS_MSG));
        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteAdminConfigImage(String adminDesignId, Boolean isLogo, Boolean isLoginLogo) {
        try {
            AdminConfigurationDesignEntity existAdminDesign = adminConfigurationDesignRepository.findById(adminDesignId)
                    .orElseThrow(() -> new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(existAdminDesign)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (isLogo){
                if (!CommonUtil.isNullOrEmpty(existAdminDesign.getLogo())){
                    String url=existAdminDesign.getLogo().substring(endpointS3Url.length());
                    amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, url);
                    existAdminDesign.setLogo(null);
                    adminConfigurationDesignRepository.save(existAdminDesign);
                    return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                            null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                                    MasterConstants.DELETED_LOGO_SUCCESS_MSG));
                }
            }
            else if (isLoginLogo) {
            	if (!CommonUtil.isNullOrEmpty(existAdminDesign.getLoginLogo())){
                    String url=existAdminDesign.getLoginLogo().substring(endpointS3Url.length());
                    amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, url);
                    existAdminDesign.setLoginLogo(null);
                    adminConfigurationDesignRepository.save(existAdminDesign);
                    return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                            null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                                    MasterConstants.DELETED_BANNER_SUCCESS_MSG));
                }
            }
            else {
                if (!CommonUtil.isNullOrEmpty(existAdminDesign.getBanner())){
                    String url=existAdminDesign.getBanner().substring(endpointS3Url.length());
                    amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, url);
                    existAdminDesign.setBanner(null);
                    adminConfigurationDesignRepository.save(existAdminDesign);
                    return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                            null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                                    MasterConstants.DELETED_BANNER_SUCCESS_MSG));
                }
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                    null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.NOT_FOUND,
                            MasterConstants.FAIL));

        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> uploadAdminConfigAndLogo(String adminConfigId, MultipartFile banner, MultipartFile logo
    		, MultipartFile loginLogo) {
        try {
            AdminConfigurationDesignEntity existAdminDesign=new AdminConfigurationDesignEntity();
            if (!CommonUtil.isNullOrEmpty(adminConfigId)){
                existAdminDesign = adminConfigurationDesignRepository.findById(adminConfigId)
                        .orElseThrow(() -> new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), 
                                Error.ERROR_NO_RECORD.getCode()));
            }
            if (CommonUtil.isNullOrEmpty(existAdminDesign)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(banner) && !banner.isEmpty()){
                File adminBannerImageFile = ImageConverterUtils.convertMultiPartToFile(banner);
                String fileName =null;
                if (!CommonUtil.isNullOrEmpty(adminConfigId)){
                    fileName = bannerFolder+adminConfigId+"/"+banner.getOriginalFilename();
                }else {
                    fileName = bannerFolder+adminConfigId+banner.getOriginalFilename();
                }
                ImageConverterUtils.uploadFileTos3bucket(fileName, adminBannerImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl =  endpointS3Url+fileName;
                existAdminDesign.setBanner(categoryImageFileUrl);
            }
            if (!CommonUtil.isNullOrEmpty(logo) && !logo.isEmpty()){
                File adminBannerImageFile = ImageConverterUtils.convertMultiPartToFile(logo);
                String fileName=null;
                if (!CommonUtil.isNullOrEmpty(adminConfigId)){
                    fileName =logoFolder+adminConfigId+"/"+logo.getOriginalFilename();
                }else {
                    fileName =logoFolder+adminConfigId+logo.getOriginalFilename();
                }
                ImageConverterUtils.uploadFileTos3bucket(fileName, adminBannerImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl =  endpointS3Url+fileName;
                existAdminDesign.setLogo(categoryImageFileUrl);
            }
            if (!CommonUtil.isNullOrEmpty(loginLogo) && !loginLogo.isEmpty()){
                File adminBannerImageFile = ImageConverterUtils.convertMultiPartToFile(loginLogo);
                String fileName=null;
                if (!CommonUtil.isNullOrEmpty(adminConfigId)){
                    fileName =logoFolder+adminConfigId+"/"+loginLogo.getOriginalFilename();
                }else {
                    fileName =logoFolder+adminConfigId+loginLogo.getOriginalFilename();
                }
                ImageConverterUtils.uploadFileTos3bucket(fileName, adminBannerImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl =  endpointS3Url+fileName;
                existAdminDesign.setLoginLogo(categoryImageFileUrl);
            }
            existAdminDesign.setStatus(Status.ACTIVE);
            if (!CommonUtil.isNullOrEmpty(existAdminDesign)) {
                AdminConfigurationDesignEntity savedAdminDesign =  adminConfigurationDesignRepository.save(existAdminDesign);
                if (!CommonUtil.isNullOrEmpty(savedAdminDesign)){
                    AdminConfigDesignDto adminConfigDesignDto=new AdminConfigDesignDto();
                    adminConfigDesignDto.setStatus(savedAdminDesign.getStatus());
                    adminConfigDesignDto.setAdminDesignId(savedAdminDesign.getAdminDesignId());
                    adminConfigDesignDto.setLogo(savedAdminDesign.getLogo());
                    adminConfigDesignDto.setFavicon(savedAdminDesign.getBanner());
                    adminConfigDesignDto.setLoginLogo(savedAdminDesign.getLoginLogo());
                    return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                            adminConfigDesignDto, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                                    MasterConstants.ADDED_ADMIN_BANNER_SUCCESS_MSG));
                }
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                    null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.NOT_ACCEPTABLE,
                            MasterConstants.UPDATED_ADMIN_BANNER_FAILED_MSG));

        }catch (RecordNotFoundException dre) {
            throw new RecordNotFoundException(Error.ERROR_NOT_EXIST.getDescription());
        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteAdminConfigId(String adminConfigId) {
        try {

            AdminConfigurationDesignEntity existAdminDesign = adminConfigurationDesignRepository.findById(adminConfigId)
                    .orElseThrow(() -> new CustomGlobalException(Error.ERROR_NO_RECORD.getDescription(), Error.ERROR_NO_RECORD.getCode()));
            if (CommonUtil.isNullOrEmpty(existAdminDesign)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            adminConfigurationDesignRepository.deleteById(adminConfigId);
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.CORE_CONFIG.getDescription(),
                    null, Domain.CORE_CONFIG.getDescription(), Utils.getStatus(HttpStatus.OK,
                             MasterConstants.DELETED_ADMIN_BANNER_SUCCESS_MSG));

        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }


}
