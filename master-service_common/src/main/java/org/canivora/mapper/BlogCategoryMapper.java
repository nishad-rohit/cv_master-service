package org.canivora.mapper;

import org.canivora.dto.BlogCategoryDto;
import org.canivora.dto.BlogDto;
import org.canivora.entity.BlogCategoryEntity;
import org.canivora.enums.Status;
import org.canivora.utils.CommonUtil;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BlogCategoryMapper {

    public static BlogCategoryEntity mapToEntity(BlogCategoryDto blogCategoryDto) {
        BlogCategoryEntity blogCategory = new BlogCategoryEntity();
        blogCategory.setTitle(blogCategoryDto.getTitle());
        blogCategory.setStatus(Status.ACTIVE);
        return blogCategory;
    }
    public static BlogCategoryEntity compareToEntity(BlogCategoryDto blogCategoryDto, BlogCategoryEntity blog) {
        blog.setTitle(blogCategoryDto.getTitle());
        blog.setStatus(blogCategoryDto.getStatus());
        return blog;
    }
    public static BlogCategoryDto mapToDto(BlogCategoryEntity blogCategoryEntity) {
        BlogCategoryDto blogCategory = new BlogCategoryDto();
        blogCategory.setBlogCategoryId(blogCategoryEntity.getBlogCategoryId());
        blogCategory.setTitle(blogCategoryEntity.getTitle());
        blogCategory.setStatus(blogCategoryEntity.getStatus());
        blogCategory.setImageUrl(blogCategoryEntity.getImageUrl());
        if (!CommonUtil.isNullOrEmpty(blogCategoryEntity.getBlog())){
            blogCategory.setBlogList(blogCategoryEntity.getBlog().stream()
                    .map(blog ->{
                        BlogDto blogDto =new BlogDto();
                        blogDto.setBlogId(blog.getBlogId());
                        blogDto.setStatus(blog.getStatus());
                        blogDto.setIsFeatured(blog.isFeatured());
                        blogDto.setSlug(blog.getSlug());
                        blogDto.setBannerImage(blog.getBannerImage());
                        blogDto.setThumbnailImage(blog.getThumbnailImage());
                        return blogDto;
                    }).collect(Collectors.toList()));
        }
        return blogCategory;
    }

    public static Sort createSort(BlogCategoryDto blogCategoryDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(blogCategoryDto.getBlogCategoryId())){
            if (blogCategoryDto.getBlogCategoryId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (blogCategoryDto.getBlogCategoryId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogCategoryDto.getTitle())) {
            if (blogCategoryDto.getTitle().equals("ASC")) {
                orders.add(Sort.Order.asc("title"));
            } else if (blogCategoryDto.getTitle().equals("DESC")) {
                orders.add(Sort.Order.desc("title"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogCategoryDto.getStatus())) {
            if (blogCategoryDto.getStatus().equals(Status.ACTIVE)) {
                orders.add(Sort.Order.asc("status"));
            } else if (blogCategoryDto.getStatus().equals(Status.INACTIVE)) {
                orders.add(Sort.Order.desc("status"));
            }
        }
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
