package org.canivora.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(Include.NON_NULL)
public class FeatureDto {
  private String featureId;
  private String featureName;
  private Integer featureLevel;
  private String featureParent;
  private String featureParentName;
  private List<Integer> pages;
  private boolean active = Boolean.TRUE;
  private Boolean status;
  private String description;
  private Set<AccessRightDto> accessRights;
  private Set<FeatureDto> children;
  private Set<String> featureIds;
}