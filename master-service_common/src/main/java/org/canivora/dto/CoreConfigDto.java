package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.Status;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CoreConfigDto {
    private String coreConfigId;
    private String code;
    private String value;
    private String channelCode;
    private String localeCode;
    private Status status;
    private Integer position;
    private String shippingMethod;
    private String title;
    private String description;
}
