package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import org.canivora.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BlogCategoryDto {
    private String blogCategoryId;
    private String title;
    private Status status;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<BlogDto> blogList;
}
