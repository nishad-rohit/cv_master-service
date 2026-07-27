package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CmsPageDto {
    private String cmsPageId;
    private String pageTitle;
    private String urlKey;
    private String htmlContent;
    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;
    private String locale;
    private String layOut;
    private String channelId;
}
