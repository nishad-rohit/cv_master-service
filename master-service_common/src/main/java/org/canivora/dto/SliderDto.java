package org.canivora.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
//@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SliderDto {
    private String sliderId;
    private String title;
    private String content;
    private String bannerImagePath;
    private LocalDateTime expireDate;
    private String channelId;
    private String locale;
    private Integer sortOrder;
    private String shortTitle;
    private String backgroundColor;
    private String url;
    private Boolean isWeb;
}
