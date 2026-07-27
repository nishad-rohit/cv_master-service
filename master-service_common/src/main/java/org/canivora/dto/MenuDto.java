package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.enums.Status;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MenuDto {
    private String menuId;
    private String title;
    private Integer position;
    private String menuUrl;
     private String iconPath;
    private String locale;
    private String parentId;
    private String parentMenuName;
    private Status status;
    private List<MenuDto> child;
}
