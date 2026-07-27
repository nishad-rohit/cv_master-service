package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ThemeFooterDto {
    private String footerId;
    private int column;
    private String sort;
    private String title;
    private String url;
    private String key;
    private String value;
    private Integer limit;
    private String icon;
    private String categoryId;
    private List<String> imagePath;
    private List<ThemeValueDto> keyValue;
    private String themeFooterName;
    private String description;
    private String content;
}
