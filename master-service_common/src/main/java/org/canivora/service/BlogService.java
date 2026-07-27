package org.canivora.service;

import java.util.List;
import javax.validation.Valid;
import org.canivora.dto.BlogDto;
import org.canivora.dto.RequestWrapperDTO;
import org.springframework.web.multipart.MultipartFile;

public interface BlogService {
    RequestWrapperDTO<BlogDto, BlogDto> addBlog(BlogDto blogDto);
     RequestWrapperDTO<String, List<BlogDto>> getBlogById(@Valid String blogId, String locale, boolean isFeatured);
    RequestWrapperDTO<BlogDto, BlogDto> updateBlog(BlogDto blogDto);
    RequestWrapperDTO<String, Object> deleteBlogById(@Valid String blogId);

    RequestWrapperDTO<String, Object> uploadABlogBannerAndThumbnail(String blogId, MultipartFile bannerImage, MultipartFile thumbnailImage);

    RequestWrapperDTO<BlogDto, List<BlogDto>> sortBlog(BlogDto blogDto, int page, int size);

    RequestWrapperDTO<String, List<BlogDto>> searchChannel(String blogQuery, BlogDto blogDto, Integer page, Integer size);
    RequestWrapperDTO<String, Object> deleteBannerImageOrThumbnailImage(String blogId, Boolean isBannerImage);

 }
