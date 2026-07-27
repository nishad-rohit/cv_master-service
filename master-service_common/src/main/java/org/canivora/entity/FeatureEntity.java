package org.canivora.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "tbl_feature")
@AllArgsConstructor
@NoArgsConstructor
public class FeatureEntity implements Serializable {
  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "feature_sequence")
  @GenericGenerator(name = "feature_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "FEA"),
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
  @Column(name = "feature_id")
  private String featureId;
  @Column(name = "feature_name")
  private String featureName;
  @Column(name = "description")
  private String description;
  @Column(name = "feature_level")
  private Integer featureLevel;
  @Column(name = "feature_parent")
  private String featureParent;
  private String pages;
  @Column(name = "status", columnDefinition = "boolean default true")
  private Boolean status;
  @Column(name = "is_visible", columnDefinition = "boolean default true")
  private Boolean visible;
  @Column(name = "created_at")
  private LocalDateTime createdAt;
  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(name = "tbl_feature_accessrights",
      joinColumns = {@JoinColumn(name = "feature_ref_id", referencedColumnName = "feature_id")},
      inverseJoinColumns = {
          @JoinColumn(name = "accessrights_id", referencedColumnName = "accessrights_id", updatable = false, insertable = false)})
  private Set<AccessRightEntity> accessRights;

  @PrePersist
  void before() {
    if (null == this.createdAt) {
      ZoneId gulfZone = ZoneId.of("Asia/Dubai");
      this.createdAt = LocalDateTime.now(gulfZone);
    }
    if (null == this.updatedAt) {
      ZoneId gulfZone = ZoneId.of("Asia/Dubai");
      this.updatedAt = LocalDateTime.now(gulfZone);
    }

    if (null == this.visible) {
      this.visible = Boolean.TRUE;
    }
  }

}
