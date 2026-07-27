package org.canivora.service;

import org.canivora.dto.BlogCategoryDto;
import org.canivora.dto.RequestWrapperDTO;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

public interface BlogCategoryService {
    RequestWrapperDTO<BlogCategoryDto, BlogCategoryDto> addBlogCategory(BlogCategoryDto blogCategoryDto);
     RequestWrapperDTO<String, BlogCategoryDto> getBlogCategoryById(@Valid String blogCategoryId);
    RequestWrapperDTO<BlogCategoryDto, BlogCategoryDto> updateBlogCategory(BlogCategoryDto blogCategoryDto);
    RequestWrapperDTO<String, Object> deleteBlogCategoryById(@Valid String blogCategoryId);

    RequestWrapperDTO<String, Object> uploadBlogCategoryImage(String blogCategoryId, MultipartFile image);

    RequestWrapperDTO<BlogCategoryDto, List<BlogCategoryDto>> sortBlog(BlogCategoryDto blogCategoryDto, int page, int size);

    RequestWrapperDTO<String, List<BlogCategoryDto>> searchBlogCategory(String blogQuery, BlogCategoryDto blogCategoryDto, Integer page, Integer size);
    RequestWrapperDTO<String, Object> deleteImage(String blogCategoryId);
    RequestWrapperDTO<Object, List<BlogCategoryDto>> allBlogCategory();

 }
