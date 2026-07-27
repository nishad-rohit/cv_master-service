package org.canivora.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.canivora.dto.BlogDto;
import org.canivora.entity.BlogCategoryEntity;
import org.canivora.entity.BlogEntity;
import org.canivora.entity.BlogTranslationEntity;
import org.canivora.entity.LocaleEntity;
import org.canivora.utils.CommonUtil;
import org.springframework.data.domain.Sort;

public class BlogMapper {

    public static BlogEntity mapToEntity(BlogDto blogDto, List<LocaleEntity> localeDto, BlogCategoryEntity blogCategory) {
        BlogEntity blogEntity =new BlogEntity();
        blogEntity.setStatus(blogDto.getStatus());
        blogEntity.setFeatured(blogDto.getIsFeatured());
        blogEntity.setSlug(blogDto.getSlug());
        blogEntity.setBlogCategory(blogCategory);
        List<BlogTranslationEntity> blogTranslationEntities = localeDto.stream()
                .map(localeEntity -> {
                    BlogTranslationEntity blogTranslation = new BlogTranslationEntity();
                    blogTranslation.setBlog(blogEntity);
                    blogTranslation.setAuthor(blogDto.getAuthor());
                    blogTranslation.setMetaTitle(blogDto.getMetaTitle());
                    blogTranslation.setMetaDescription(blogDto.getMetaDescription());
                    blogTranslation.setShortDescription(blogDto.getShortDescription());
                    blogTranslation.setTitle(blogDto.getTitle());
                    blogTranslation.setShortTitle(blogDto.getShortTitle());
                    blogTranslation.setMetaKeywords(blogDto.getMetaKeywords());
                    blogTranslation.setDescription(blogDto.getDescription());
                    blogTranslation.setPublishedAt(blogDto.getPublishedAt());
                    blogTranslation.setLocale(localeEntity.getCode());
                    return blogTranslation;
                }).collect(Collectors.toList());
        blogEntity.setBlogTranslation(blogTranslationEntities);
        return blogEntity;
    }

    public static BlogDto mapToDto(BlogEntity blogEntity, String locale) {
        BlogDto blogDto =new BlogDto();
        blogDto.setBlogId(blogEntity.getBlogId());
        blogDto.setStatus(blogEntity.getStatus());
        blogDto.setIsFeatured(blogEntity.isFeatured());
        blogDto.setSlug(blogEntity.getSlug());
        blogDto.setBannerImage(blogEntity.getBannerImage());
        blogDto.setThumbnailImage(blogEntity.getThumbnailImage());
        if (!CommonUtil.isNullOrEmpty(blogEntity.getBlogCategory())){
            blogDto.setBlogCategoryId(blogEntity.getBlogCategory().getBlogCategoryId());
        }
        if (!CommonUtil.isNullOrEmpty(blogEntity.getBlogTranslation())){
            blogEntity.getBlogTranslation().stream()
                    .filter(blogTranslationLocale -> blogTranslationLocale.getLocale().equalsIgnoreCase(locale))
                    .peek(blogTranslation -> {
                        blogDto.setAuthor(blogTranslation.getAuthor());
                        blogDto.setMetaTitle(blogTranslation.getMetaTitle());
                        blogDto.setMetaDescription(blogTranslation.getMetaDescription());
                        blogDto.setTitle(blogTranslation.getTitle());
                        blogDto.setShortTitle(blogTranslation.getShortTitle());
                        blogDto.setShortDescription(blogTranslation.getShortDescription());
                        blogDto.setMetaKeywords(blogTranslation.getMetaKeywords());
                         blogDto.setDescription(blogTranslation.getDescription());
                        blogDto.setPublishedAt(blogTranslation.getPublishedAt());
                        blogDto.setLocale(blogTranslation.getLocale());
                    }).collect(Collectors.toList());
            return blogDto;
        }
        return blogDto;
    }

    public static BlogEntity updateToEntity(BlogDto blogDto, BlogEntity blogEntity, BlogCategoryEntity blogCategory) {
        blogEntity.setStatus(blogDto.getStatus());
        blogEntity.setFeatured(blogDto.getIsFeatured());
        blogEntity.setBlogCategory(blogCategory);
        blogEntity.getBlogTranslation().stream()
                .filter(blog -> blog.getLocale().equalsIgnoreCase(blogDto.getLocale()))
                .findFirst()
                .ifPresent(blogTranslation -> {
                    blogTranslation.setBlog(blogEntity);
                    blogTranslation.setAuthor(blogDto.getAuthor());
                    blogTranslation.setMetaTitle(blogDto.getMetaTitle());
                    blogTranslation.setMetaDescription(blogDto.getMetaDescription());
                    blogTranslation.setShortDescription(blogDto.getShortDescription());
                    blogTranslation.setTitle(blogDto.getTitle());
                    blogTranslation.setShortTitle(blogDto.getShortTitle());
                    blogTranslation.setMetaKeywords(blogDto.getMetaKeywords());
                  blogTranslation.setDescription(blogDto.getDescription());
                     blogTranslation.setPublishedAt(blogDto.getPublishedAt());

                });

        return blogEntity;
    }

    public static Sort createSort(BlogDto blogDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(blogDto.getBlogId())){
            if (blogDto.getBlogId().equals("ASC")){
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (blogDto.getBlogId().equals("DESC")){
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogDto.getTitle())) {
            if (blogDto.getTitle().equals("ASC")) {
                orders.add(Sort.Order.asc("blogTranslation.title"));
            } else if (blogDto.getTitle().equals("DESC")) {
                orders.add(Sort.Order.desc("blogTranslation.title"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogDto.getMetaTitle())) {
            if (blogDto.getMetaTitle().equals("ASC")) {
                orders.add(Sort.Order.asc("blogTranslation.metaTitle"));
            } else if (blogDto.getMetaTitle().equals("DESC")) {
                orders.add(Sort.Order.desc("blogTranslation.metaTitle"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogDto.getLocale())) {
            if (blogDto.getLocale().equals("ASC")) {
                orders.add(Sort.Order.asc("blogTranslation.locale"));
            } else if (blogDto.getLocale().equals("DESC")) {
                orders.add(Sort.Order.desc("blogTranslation.locale"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogDto.getAuthor())) {
            if (blogDto.getAuthor().equals("ASC")) {
                orders.add(Sort.Order.asc("blogTranslation.author"));
            } else if (blogDto.getAuthor().equals("DESC")) {
                orders.add(Sort.Order.desc("blogTranslation.author"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogDto.getStatus())) {
            if (blogDto.getStatus().equals(Boolean.TRUE)) {
                orders.add(Sort.Order.asc("status"));
            } else if (blogDto.getStatus().equals(Boolean.FALSE)) {
                orders.add(Sort.Order.desc("status"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogDto.getIsFeatured())) {
            if (blogDto.getIsFeatured().equals(Boolean.TRUE)) {
                orders.add(Sort.Order.asc("isFeatured"));
            } else if (blogDto.getIsFeatured().equals(Boolean.FALSE)) {
                orders.add(Sort.Order.desc("isFeatured"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(blogDto.getBlogCategoryId())) {
            if (blogDto.getBlogCategoryId().equals("ASC")) {
                orders.add(Sort.Order.asc("blogCategory.blogCategoryId"));
            } else if (blogDto.getBlogCategoryId().equals("DESC")) {
                orders.add(Sort.Order.desc("blogCategory.blogCategoryId"));
            }
        }


        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}
