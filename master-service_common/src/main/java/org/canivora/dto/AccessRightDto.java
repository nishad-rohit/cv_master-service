package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class AccessRightDto {

    @JsonProperty("AccessRightId")
    private String accessRightId;

    @JsonProperty("AccessRightName")
    private String accessRightName;

}
