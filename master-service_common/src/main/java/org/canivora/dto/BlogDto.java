package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BlogDto {
    private String blogId;
    private String blogCategoryId;
    private String title;
    private String shortTitle;
    private String description;
    private String shortDescription;
    private String slug;
    private String thumbnailImage;
    private String bannerImage;
    private Boolean status;
    private Boolean isFeatured;
    private String publishedAt;
    private String author;
    private String metaTitle;
    private String metaDescription;
    private String locale;
    private List<String> metaKeywords;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
