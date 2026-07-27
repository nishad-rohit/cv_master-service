package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.LocaleDirection;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LocaleDto {
    private String localeId;
    private String code;
    private String name;
    private LocaleDirection direction;
    private String localeImage;
    private int page;
    private int size;
    private String methodType;
}
