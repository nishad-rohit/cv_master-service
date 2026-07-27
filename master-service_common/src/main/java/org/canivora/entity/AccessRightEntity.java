package org.canivora.entity;

import lombok.*;
import org.canivora.utils.CustomSequenceGenerator;
import org.hibernate.annotations.GenericGenerator;
import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Getter
@Setter
@Entity
@Table(name = "tbl_accessrights")
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AccessRightEntity implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "accessrights_sequence")
  @GenericGenerator(name = "accessrights_sequence", strategy = "org.canivora.utils.CustomSequenceGenerator", parameters = {
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.INCREMENT_PARAM, value = "1"),
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.VALUE_PREFIX_PARAMETER, value = "AR"),
      @org.hibernate.annotations.Parameter(name = CustomSequenceGenerator.NUMBER_FORMAT_PARAMETER, value = "%d")})
  @Column(name = "accessrights_id")
  private String accessRightId;

  @Column(name = "accessrights_name")
  private String accessRightName;

  @Column(name = "status", columnDefinition = "boolean default true")
  private Boolean status;

  @Column(name = "created_at")
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @PrePersist
  void preInsert() {
      if (null == this.status) {
          this.status = Boolean.TRUE;
      }

    if (null == this.createdAt) {
      ZoneId gulfZone = ZoneId.of("Asia/Dubai");
      this.createdAt = LocalDateTime.now(gulfZone);
    }
    if (null == this.updatedAt) {
      ZoneId gulfZone = ZoneId.of("Asia/Dubai");
      this.updatedAt = LocalDateTime.now(gulfZone);
    }
  }
}
