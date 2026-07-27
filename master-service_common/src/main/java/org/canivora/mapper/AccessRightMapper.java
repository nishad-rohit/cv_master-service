package org.canivora.mapper;

import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.canivora.builder.AccessRightBuilder;
import org.canivora.dto.AccessRightDto;
import org.canivora.entity.AccessRightEntity;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
@NoArgsConstructor
public class AccessRightMapper {

  public static AccessRightBuilder mapToAccessRightsBuilder(AccessRightEntity entity) {

    return AccessRightBuilder.builder().accessRightId(entity.getAccessRightId())
            .accessRightName(entity.getAccessRightName())
            .build();
  }

  public static AccessRightEntity mapToAccessRightsEntity(AccessRightDto dto) {

    AccessRightEntity entity = new AccessRightEntity();
    entity.setAccessRightId(dto.getAccessRightId());
    entity.setAccessRightName(dto.getAccessRightName());
    entity.setStatus(Boolean.TRUE);
    return entity;

  }

  public static AccessRightDto mapToAccessRightDTO(AccessRightEntity accessRightEntity) {

    AccessRightDto accessRight = new AccessRightDto();
    accessRight.setAccessRightId(accessRightEntity.getAccessRightId());
    accessRight.setAccessRightName(accessRightEntity.getAccessRightName());
    return accessRight;

  }

  public static List<AccessRightEntity> mapToAccessRightsEntity(List<AccessRightDto> dtos) {
    return dtos.stream().map(AccessRightMapper::mapToAccessRightsEntity)
            .collect(Collectors.toList());
  }

  public static AccessRightEntity compareToUpdateAccessRights(AccessRightDto accessRights,
      AccessRightEntity accessRightsEntity) {
    if (StringUtils.isNotBlank(accessRights.getAccessRightName())
            && !accessRights.getAccessRightName().equals(accessRightsEntity.getAccessRightName())) {
      accessRightsEntity.setAccessRightName(accessRights.getAccessRightName());
    }
    ZoneId gulfZone = ZoneId.of("Asia/Dubai");
    LocalDateTime localDateTime = LocalDateTime.now(gulfZone);
    accessRightsEntity.setUpdatedAt(localDateTime);

     return accessRightsEntity;

  }
}