package org.canivora.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder
@ToString
public class AccessRightBuilder {
    private String accessRightId;
    private String accessRightName;

}
