package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TaxCategoryDto {
    private String taxId;
    private String code;
    private String name;
    private String description;
    private List<String> taxName;
    private int page;
    private int size;
}
