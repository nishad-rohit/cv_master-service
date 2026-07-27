package org.canivora.builder;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.List;
import java.util.Set;

@Getter
@Builder
@ToString
public class FeatureBuilder {
    private String featureId;
    private String featureName;
    private Integer featureLevel;
    private String featureParent;
    private List<Integer> pages;
    private Boolean active;
    private Boolean status;
    private String description;
    private Set<AccessRightBuilder> accessRights;
}