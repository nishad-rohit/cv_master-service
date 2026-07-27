package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.BlogCategoryDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.entity.BlogCategoryEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.enums.Status;
import org.canivora.exception.CustomGlobalException;
import org.canivora.mapper.BlogCategoryMapper;
import org.canivora.repository.BlogCategoryRepository;
import org.canivora.service.BlogCategoryService;
import org.canivora.utils.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BlogCategoryServiceImpl implements BlogCategoryService {
    private final BlogCategoryRepository blogCategoryRepository;
    private final AmazonS3Config amazonS3Config;

    @Value("${amazon.s3.properties.bucket-name}")
    private String bucketName;

    @Value("${amazon.s3.properties.blog-category-folder}")
    private String blogFolder;

    @Value("${amazon.s3.properties.endpoint-url}")
    private String endpointS3Url;

    @Override
    public RequestWrapperDTO<BlogCategoryDto, BlogCategoryDto> addBlogCategory(BlogCategoryDto blogCategoryDto) {
        try {
            if(CommonUtil.isNullOrEmpty(blogCategoryDto.getTitle())){
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(),Error.ERROR_NO_RECORD.getDescription());
            }
            BlogCategoryEntity blog = blogCategoryRepository.findByTitle(blogCategoryDto.getTitle());
            if(!CommonUtil.isNullOrEmpty(blog)){
                throw new CustomGlobalException(Error.ERROR_DUPLICATE_REQUEST.getCode(), MasterConstants.ADDED_BLOG_CATEGORY_DUPLICATE_MSG);
            }
            BlogCategoryEntity blogEntity = blogCategoryRepository.save(BlogCategoryMapper.mapToEntity(blogCategoryDto));
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.BLOG.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
             return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG_CATEGORY.getDescription(),
                     BlogCategoryMapper.mapToDto(blogEntity),
                    Domain.BLOG_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_BLOG_CATEGORY_SUCCESS_MSG));
        } catch (CustomGlobalException ex) {
            throw new CustomGlobalException(ex.getCode(), ex.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<String, BlogCategoryDto> getBlogCategoryById(String blogCategoryId) {
        try {
            BlogCategoryEntity blogEntity = blogCategoryRepository.findByBlogCategoryIdAndIsDeleted(blogCategoryId, Boolean.FALSE);
            if(CommonUtil.isNullOrEmpty(blogEntity)){
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(),Error.ERROR_NO_RECORD.getDescription());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG_CATEGORY.getDescription(),
                    BlogCategoryMapper.mapToDto(blogEntity),
                    Domain.BLOG_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (CustomGlobalException ex) {
            throw new CustomGlobalException(ex.getCode(), ex.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<BlogCategoryDto, BlogCategoryDto> updateBlogCategory(BlogCategoryDto blogCategoryDto) {
        try {
            if(CommonUtil.isNullOrEmpty(blogCategoryDto.getBlogCategoryId())){
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(),Error.ERROR_NO_RECORD.getDescription());
            }
            BlogCategoryEntity blog = blogCategoryRepository.findByBlogCategoryIdAndIsDeleted(
                    blogCategoryDto.getBlogCategoryId(), Boolean.FALSE);
            if(CommonUtil.isNullOrEmpty(blog)){
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(),Error.ERROR_NO_RECORD.getDescription());
            }
            BlogCategoryEntity blogEntity = blogCategoryRepository.save(BlogCategoryMapper.compareToEntity(blogCategoryDto, blog));
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(String.format(Error.ERROR_CREATE.getDescription(), Domain.BLOG.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG_CATEGORY.getDescription(),
                    BlogCategoryMapper.mapToDto(blogEntity),
                    Domain.BLOG_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.UPDATED_BLOG_CATEGORY_SUCCESS_MSG));
        } catch (CustomGlobalException ex) {
            throw new CustomGlobalException(ex.getCode(), ex.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteBlogCategoryById(String blogCategoryId) {
        try {
            BlogCategoryEntity blogEntity = blogCategoryRepository.findByBlogCategoryIdAndIsDeleted(blogCategoryId, Boolean.FALSE);
            if(CommonUtil.isNullOrEmpty(blogEntity)){
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(),Error.ERROR_NO_RECORD.getDescription());
            }
            blogEntity.setDeleted(Boolean.TRUE);
            blogCategoryRepository.save(blogEntity);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG_CATEGORY.getDescription(),
                    null,
                    Domain.BLOG_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.DELETED_BLOG_CATEGORY_SUCCESS_MSG));
        } catch (CustomGlobalException ex) {
            throw new CustomGlobalException(ex.getCode(), ex.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> uploadBlogCategoryImage(String blogCategoryId, MultipartFile image) {
        try {
            BlogCategoryEntity blogEntity = blogCategoryRepository.findByBlogCategoryIdAndIsDeleted(blogCategoryId, Boolean.FALSE);
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(image) && !image.isEmpty()){
                File adminBannerImageFile = ImageConverterUtils.convertMultiPartToFile(image);
                String fileName=null;
                if (!CommonUtil.isNullOrEmpty(blogCategoryId)){
                    fileName =blogFolder+"/"+blogCategoryId+"_"+image.getOriginalFilename();
                }
                ImageConverterUtils.uploadFileTos3bucket(fileName, adminBannerImageFile, bucketName, amazonS3Config);
                String categoryImageFileUrl =  endpointS3Url+fileName;
                blogEntity.setImageUrl(categoryImageFileUrl);
            }
            if (!CommonUtil.isNullOrEmpty(blogEntity.getImageUrl()) || !CommonUtil.isNullOrEmpty(blogEntity.getImageUrl())){
                BlogCategoryEntity savedBlogEntity = blogCategoryRepository.save(blogEntity);
                return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG_CATEGORY.getDescription(),
                        BlogCategoryMapper.mapToDto(savedBlogEntity), Domain.BLOG_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK,
                                MasterConstants.UPDATED_BLOG_CATEGORY_IMAGE_SUCCESS_MSG));
            }
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                    null, Domain.BLOG.getDescription(), Utils.getStatus(HttpStatus.NOT_FOUND, MasterConstants.FAIL));

        }catch (CustomGlobalException ex)
        {
            throw new CustomGlobalException(ex.getCode(), ex.getMessage());
        } catch (IOException e)
        {
            throw new CustomGlobalException(e.getMessage(), e.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<BlogCategoryDto, List<BlogCategoryDto>> sortBlog(BlogCategoryDto blogCategoryDto, int page, int size) {
        try {
            Specification<BlogCategoryEntity> notDeleted =
                    (root, query, cb) -> cb.isFalse(root.get("isDeleted"));
            Pageable pageable = PageRequest.of(
                    page, size, BlogCategoryMapper.createSort(blogCategoryDto));
            Page<BlogCategoryEntity> blogEntities =
                    blogCategoryRepository.findAll(notDeleted, pageable);

             if (blogEntities.isEmpty()) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(blogEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG.getDescription(),
                    blogEntities.stream().map(BlogCategoryMapper::mapToDto).collect(Collectors.toList()),
                    Domain.BLOG.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (CustomGlobalException e) {
            throw new CustomGlobalException(Error.ERROR_UPDATE.getCode(), Error.ERROR_UPDATE.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<BlogCategoryDto>> searchBlogCategory(String blogQuery, BlogCategoryDto blogCategoryDto, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(blogQuery)) {
                throw new CustomGlobalException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
            }
            Page<BlogCategoryEntity> blogEntities= blogCategoryRepository.searchBlog(blogQuery,
                    PageRequest.of(page, size, BlogCategoryMapper.createSort(blogCategoryDto)));
            if (CommonUtil.isNullOrEmpty(blogEntities)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(blogEntities);

            return CommonRequestWrapperUtil.buildRequestWrapper(blogQuery, Domain.BLOG_CATEGORY.getDescription(),
                    blogEntities.stream()
                            .map(BlogCategoryMapper::mapToDto).collect(Collectors.toList()),
                    Domain.BLOG_CATEGORY.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        }
        catch (CustomGlobalException e)
        {
            throw new CustomGlobalException(e.getCode(), e.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<String, Object> deleteImage(String blogCategoryId) {
        try {
            BlogCategoryEntity blogEntity = blogCategoryRepository.findByBlogCategoryIdAndIsDeleted(blogCategoryId, Boolean.FALSE);
            if (CommonUtil.isNullOrEmpty(blogEntity)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }
            if (!CommonUtil.isNullOrEmpty(blogEntity.getImageUrl())) {
                    String subString = blogEntity.getImageUrl().substring(endpointS3Url.length());
                    amazonS3Config.getAmazonS3Instance().deleteObject(bucketName, subString);
                    blogEntity.setImageUrl("");
                }

            BlogCategoryEntity savedBlogEntity =blogCategoryRepository.save(blogEntity);
            if (CommonUtil.isNullOrEmpty(savedBlogEntity)) {
                throw new CustomGlobalException(MasterConstants.FAILED_CODE, MasterConstants.DELETED_BLOG_IMAGE_FAILED_MSG);
            }

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG_CATEGORY.getDescription(),
                    null, Domain.BLOG_CATEGORY.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.DELETED_BLOG_CATEGORY_IMAGE_SUCCESS_MSG));
        } catch (CustomGlobalException e){
            throw new CustomGlobalException(e.getCode(), e.getMessage());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<BlogCategoryDto>> allBlogCategory() {
        try {

            List<BlogCategoryEntity> blogEntities= blogCategoryRepository.findByIsDeletedAndStatus(Boolean.FALSE, Status.ACTIVE);
            if (CommonUtil.isNullOrEmpty(blogEntities)) {
                throw new CustomGlobalException(Error.ERROR_NO_RECORD.getCode(), Error.ERROR_NO_RECORD.getDescription());
            }

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.BLOG_CATEGORY.getDescription(),
                    blogEntities.stream()
                            .map(BlogCategoryMapper::mapToDto).collect(Collectors.toList()),
                    Domain.BLOG_CATEGORY.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        }
        catch (CustomGlobalException e)
        {
            throw new CustomGlobalException(e.getCode(), e.getMessage());
        }
    }
}
