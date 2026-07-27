package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.ThemeFooterType;
import org.canivora.dto.product.ProductDto;
import org.canivora.enums.Status;

import java.util.List;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ThemeDto {
    private String themeId;
    private String channelId;
    private String themeName;
    private ThemeFooterType type;
    private int sortOrder;
    private List<ThemeFooterDto> footerLinks;
    private Status status;
    private String statusOrder;
    private int page;
    private int size; 
    private String order;
    private String sortType;
    private String categoryId;
    private String locale;
    private String title;
    private String subtitle;
    private List<ProductDto> productDtoList;
}