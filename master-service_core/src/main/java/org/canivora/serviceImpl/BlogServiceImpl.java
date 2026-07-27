package org.canivora.serviceImpl;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.BlogDto;
import org.canivora.dto.ChannelDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.entity.BlogCategoryEntity;
import org.canivora.entity.BlogEntity;
import org.canivora.entity.LocaleEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.CustomGlobalException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.mapper.BlogMapper;
import org.canivora.repository.BlogCategoryRepository;
import org.canivora.repository.BlogRepository;
import org.canivora.repository.LocaleRepository;
import org.canivora.service.BlogCategoryService;
import org.canivora.service.BlogService;
import org.canivora.service.ChannelService;
import org.canivora.utils.AmazonS3Config;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.ImageConverterUtils;
import org.canivora.utils.Utils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class BlogServiceImpl implements BlogService {
    private final BlogRepository blogRepository;
    private final LocaleRepository localeRepository;
    private final ChannelService channelService;
    private final AmazonS3Config amazonS3Config;
    private final BlogCategoryRepository blogCategoryRepository;

    @Value("${amazon.s3.properties.bucket-name}")
    private String bucketName;

    @Value("${amazon.s3.properties.blog-folder}")
    private String blogFolder;

    @Value("${amazon.s3.properties.endpoint-url}")
    private String endpointS3Url;

    @Override
    public RequestWrapperDTO<BlogDto, BlogDto> addBlog(BlogDto blogDto) {
            try {
                List<LocaleEntity> localeDto = localeRepository.findByIsDeleted(Boolean.FALSE);
                if (CommonUtil.isNullOrEmpty(localeDto)) {
                    throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
                }
              BlogCategoryEntity blogCategory = blogCategoryRepository.findByBlogCategoryIdAndIsDeleted(blogDto.getBlogCategoryId(), Boolean.FALSE);
                if (CommonUtil.isNullOrEmpty(blogCategory)) {
                    throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
                }
                BlogEntity blogEntity = blogRepository.save(BlogMapper.mapToEntity(blogDto, localeDto, blogCategory));
                if (CommonUtil.isNullOrEmpty(blogEntity)) {
                    throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.BLOG.getDescription()),
                            Error.ERROR_CREATE.getCode());
                }
                ChannelDto channelDto = channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
                if (CommonUtil.isNullOrEmpty(channelDto)) {
                    throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
                }
                String locale = channelDto.getDefaultLocale();
                return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                        BlogMapper.mapToDto(blogEntity, locale),
                        Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_BLOG_SUCCESS_MSG));
            } catch (Exception ex) {
                ex.printStackTrace();
            }/* catch (CustomGlobalException ex) {
                throw new CustomGlobalException(ex.getCode(), ex.getMessage());
            }*/
        return null;
    }

    @Override
    public RequestWrapperDTO<String, List<BlogDto>> getBlogById(String blogId, String locale, boolean isFeatured) {
        try {
            List<BlogEntity> blogEntity =null;
            if (isFeatured){
                blogEntity = blogRepository.findTop2ByIsDeletedAndIsFeatured(Boolean.FALSE, Boolean.TRUE);
                if (CommonUtil.isNullOrEmpty(blogEntity)) {
                    throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
                }
                return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                        blogEntity.stream().map(blog -> BlogMapper.mapToDto(blog, locale)).collect(Collectors.toList()),
                        Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
            }
            BlogEntity blog = blogRepository.findByBlogIdAndIsDeletedAndBlogTranslationLocale(blogId, Boolean.FALSE, locale);
            if (CommonUtil.isNullOrEmpty(blog)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            blogEntity = new ArrayList<>();
            blogEntity.add(blog);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                    blogEntity.stream().map(blogg -> BlogMapper.mapToDto(blogg, locale)).collect(Collectors.toList()),
                    Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (CustomGlobalException ex) {
            throw new CustomGlobalException(ex.getCode(), ex.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<BlogDto, BlogDto> updateBlog(BlogDto blogDto) {
        try {
            List<LocaleEntity> localeDto = localeRepository.findByIsDeleted(Boolean.FALSE);
            if (CommonUtil.isNullOrEmpty(localeDto)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            BlogEntity blogEntity = blogRepository.findById(blogDto.getBlogId()).get();
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            BlogCategoryEntity blogCategory = blogCategoryRepository.findByBlogCategoryIdAndIsDeleted(blogDto.getBlogCategoryId(), Boolean.FALSE);
            if (CommonUtil.isNullOrEmpty(blogCategory)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            BlogEntity updatedBlogEntity = blogRepository.save(BlogMapper.updateToEntity(blogDto, blogEntity, blogCategory));
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.BLOG.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                    BlogMapper.mapToDto(updatedBlogEntity, blogDto.getLocale()),
                    Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_BLOG_SUCCESS_MSG));
        } catch (CustomGlobalException ex) {
            throw new CustomGlobalException(ex.getCode(), ex.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteBlogById(String blogId) {
        try {
            if (StringUtils.isBlank(blogId) ) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            BlogEntity blogEntity = blogRepository.findById(blogId).get();
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            blogRepository.deleteById(blogId);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                    null, Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.DELETED_BLOG_SUCCESS_MSG));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> uploadABlogBannerAndThumbnail(String blogId, MultipartFile bannerImage, MultipartFile thumbnailImage) {
        try {
            BlogEntity blogEntity = blogRepository.findById(blogId).get();
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(bannerImage) && !bannerImage.isEmpty()){
                File adminBannerImageFile = ImageConverterUtils.convertMultiPartToFile(bannerImage);
                String fileName=null;
                if (!CommonUtil.isNullOrEmpty(blogId)){
                    fileName =blogFolder+"Banner"+"/"+blogId+"_"+bannerImage.getOriginalFilename();
                }else {
                    fileName =blogFolder+"Banner"+"/"+blogId+"_"+bannerImage.getOriginalFilename();
                }
                ImageConverterUtils.uploadFileTos3bucket(fileName, adminBannerImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl =  endpointS3Url+fileName;
                blogEntity.setBannerImage(categoryImageFileUrl);
            }
            if (!CommonUtil.isNullOrEmpty(thumbnailImage) && !thumbnailImage.isEmpty()){
                File adminBannerImageFile = ImageConverterUtils.convertMultiPartToFile(thumbnailImage);
                String fileName=null;
                if (!CommonUtil.isNullOrEmpty(blogId)){
                    fileName =blogFolder+"Thumbnail"+"/"+blogId+"_"+thumbnailImage.getOriginalFilename();
                }else {
                    fileName =blogFolder+"Thumbnail"+"/"+blogId+"_"+thumbnailImage.getOriginalFilename();
                }
                ImageConverterUtils.uploadFileTos3bucket(fileName, adminBannerImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl =  endpointS3Url+fileName;
                blogEntity.setThumbnailImage(categoryImageFileUrl);
            }
            if (!CommonUtil.isNullOrEmpty(blogEntity.getBannerImage()) || !CommonUtil.isNullOrEmpty(blogEntity.getBannerImage())){
                BlogEntity savedBlogEntity = blogRepository.save(blogEntity);
                return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                        BlogMapper.mapToDto(savedBlogEntity, null), Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.OK,
                                MasterConstants.UPDATED_BLOG_THUMBNAIL_SUCCESS_MSG));
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                    null, Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.NOT_FOUND, MasterConstants.FAIL));

        }catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<BlogDto, List<BlogDto>> sortBlog(BlogDto blogDto, int page, int size) {
        try {

            Page<BlogEntity> blogEntities = blogRepository.findAll(
                    PageRequest.of(page, size, Objects.requireNonNull(BlogMapper.createSort(blogDto))));
            if (blogEntities.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            ChannelDto channelDto = channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
            if (CommonUtil.isNullOrEmpty(channelDto)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            String locale = channelDto.getDefaultLocale();

            List<BlogDto> localeList = blogEntities.stream()
                    .map(blogEntity -> BlogMapper.mapToDto(blogEntity, locale))
                    .collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(localeList)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(blogEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                    localeList, Domain.BLOG.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (CustomGlobalException e) {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<BlogDto>>  searchChannel(String blogQuery, BlogDto blogDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(blogQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<BlogEntity> blogEntities= blogRepository.searchBlog(blogQuery,
                    PageRequest.of(page, size, BlogMapper.createSort(blogDto)));
            if (CommonUtil.isNullOrEmpty(blogEntities)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(blogEntities);
            ChannelDto channelDto = channelService.getDefaultChannel().getResponse().get(Domain.CHANNEL.getDescription());
            if (CommonUtil.isNullOrEmpty(channelDto)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            String locale = channelDto.getDefaultLocale();

            return CommonRequestWrapperUtil.buildRequestWrapper(blogQuery, Domain.BLOG.getDescription(),
                    blogEntities.stream()
                            .map(blogEntity -> BlogMapper.mapToDto(blogEntity, locale)).collect(Collectors.toList()),
                    Domain.BLOG.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }
        catch (CustomGlobalException e)
        {
            throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteBannerImageOrThumbnailImage(String blogId, Boolean isBannerImage) {
        try {
            BlogEntity blogEntity = blogRepository.findById(blogId).get();
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }

                 if (isBannerImage) {
                    if (!CommonUtil.isNullOrEmpty(blogEntity.getBannerImage())) {
                        String subString = blogEntity.getBannerImage().substring(endpointS3Url.length());
                        amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, subString);
                        blogEntity.setBannerImage("");
                    }
                } else {
                    if (!CommonUtil.isNullOrEmpty(blogEntity.getThumbnailImage())) {
                        String categoryIconPath = blogEntity.getThumbnailImage().substring(endpointS3Url.length());
                        amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, categoryIconPath);
                        blogEntity.setThumbnailImage("");
                    }
                }

            BlogEntity savedBlogEntity =blogRepository.save(blogEntity);
            if (CommonUtil.isNullOrEmpty(savedBlogEntity)) {
                throw new CustomGlobalException(MasterConstants.FAILED_CODE, MasterConstants.DELETED_BLOG_IMAGE_FAILED_MSG);
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                    null, Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.DELETED_BLOG_IMAGE_SUCCESS_MSG));
        } catch (Exception e)
        {
            throw new CustomGlobalException(Error.ERROR_DELETE.getCode(), Error.ERROR_DELETE.getDescription());
        }
    }

}
