package org.canivora.mapper;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.SetUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.exception.DuplicatePostRecordException;
import org.canivora.exception.DuplicateRecordException;
import org.canivora.exception.RecordNotFoundException;
import org.canivora.repository.AccessRightRepository;
import org.canivora.repository.FeatureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.canivora.dto.FeatureDto;
import org.canivora.entity.AccessRightEntity;
import org.canivora.entity.FeatureEntity;
import org.canivora.utils.CommonUtil;
import org.canivora.utils.Utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@RequiredArgsConstructor
public class FeatureMapper {
    private static FeatureRepository featureRepository;
    private static AccessRightRepository accessRightRepository;
    @Autowired
    public FeatureMapper(FeatureRepository featureRepository, AccessRightRepository accessRightRepository) {
        FeatureMapper.featureRepository = featureRepository;
        FeatureMapper.accessRightRepository = accessRightRepository;
     }
    public static FeatureDto mapToFeatureDto(FeatureEntity entity) {
        FeatureDto featureDto = new FeatureDto();
        featureDto.setFeatureId(entity.getFeatureId());
        featureDto.setFeatureName(entity.getFeatureName());
        featureDto.setFeatureLevel(entity.getFeatureLevel());
        if (!CommonUtil.isNullOrEmpty(entity.getFeatureParent())){
            FeatureEntity featureEntity = featureRepository.findById(entity.getFeatureId()).orElse(null);
            if (!CommonUtil.isNullOrEmpty(featureEntity)){
                featureDto.setFeatureParentName(featureEntity.getFeatureName());

            }
            featureDto.setFeatureParent(entity.getFeatureParent());
        }
        featureDto.setStatus(entity.getStatus());
        featureDto.setDescription(entity.getDescription());
         featureDto.setAccessRights(CollectionUtils.isNotEmpty(entity.getAccessRights()) ? entity.getAccessRights().stream()
                .map(AccessRightMapper::mapToAccessRightDTO)
                .collect(Collectors.toSet()) : SetUtils.emptySet());
        return featureDto;
    }

    public static FeatureEntity mapToFeatureEntity(FeatureDto dto) {
        FeatureEntity featureEntity = new FeatureEntity();
         featureEntity.setFeatureName(dto.getFeatureName());
        if (StringUtils.isNotEmpty(dto.getDescription())) {
            featureEntity.setDescription(dto.getDescription());
        }
        if (ObjectUtils.isNotEmpty(dto.getFeatureLevel())) {
            featureEntity.setFeatureLevel(dto.getFeatureLevel());
        }
        featureEntity.setFeatureParent(dto.getFeatureParent());
        if (CollectionUtils.isNotEmpty(dto.getAccessRights())) {
            featureEntity.setAccessRights(
                    dto.getAccessRights().stream().map(AccessRightMapper::mapToAccessRightsEntity)
                            .collect(Collectors.toSet()));
        }
        if (CollectionUtils.isNotEmpty(dto.getPages())){
            featureEntity.setPages(dto.getPages().stream().map(Object::toString).collect(Collectors.joining(", ")));
        }
        featureEntity.setStatus(Boolean.TRUE);
        featureEntity.setVisible(Boolean.TRUE);
        return featureEntity;
    }

    public static FeatureDto mapToFeatureDTO(FeatureEntity featureEntity) {
        FeatureDto feature = new FeatureDto();
        feature.setFeatureId(featureEntity.getFeatureId());
        feature.setFeatureName(featureEntity.getFeatureName());
        feature.setStatus(featureEntity.getStatus());
        if (ObjectUtils.isNotEmpty(featureEntity.getFeatureLevel())) {
            feature.setFeatureLevel(featureEntity.getFeatureLevel());
        }
        feature.setFeatureParent(featureEntity.getFeatureParent());
        if (CollectionUtils.isNotEmpty(featureEntity.getAccessRights())) {
            feature.setAccessRights(featureEntity.getAccessRights().stream()
                    .filter(access -> ObjectUtils.isNotEmpty(access.getStatus()) && access.getStatus())
                    .map(AccessRightMapper::mapToAccessRightDTO).collect(Collectors.toSet()));
        }
        if (!CommonUtil.isNullOrEmpty(featureEntity.getPages())) {
            feature.setPages(Stream.of(featureEntity.getPages().split(", ")).map(Integer::parseInt).collect(Collectors.toList()));
        }
        return feature;
    }

    public static List<FeatureEntity> mapToFeatureEntity(List<FeatureDto> dtos) {
        return dtos.stream().map(FeatureMapper::mapToFeatureEntity).collect(Collectors.toList());
    }

    public static FeatureEntity compareToUpdateFeature(FeatureDto feature, FeatureEntity featureEntity) {
        if (!CommonUtil.isNullOrEmpty(feature.getFeatureName())) {
            featureEntity.setFeatureName(feature.getFeatureName());
        }
        if (StringUtils.isNotBlank(feature.getDescription())) {
            featureEntity.setDescription(feature.getDescription());
        }
        if (!CommonUtil.isNullOrEmpty(feature.getStatus())) {
            featureEntity.setStatus(feature.getStatus());
        }
        featureEntity.setFeatureParent(feature.getFeatureParent());
        if (StringUtils.isNotBlank(feature.getFeatureParent()) && !feature.getFeatureParent()
                .equals(featureEntity.getFeatureParent())) {
            featureEntity.setFeatureParent(feature.getFeatureParent());
        }
        if (CollectionUtils.isNotEmpty(feature.getAccessRights()) && !feature.getAccessRights().stream()
                .allMatch(featureDto -> featureEntity.getAccessRights().stream()
                        .anyMatch(entity -> featureDto.getAccessRightId()
                                .contentEquals(entity.getAccessRightId())))) {
            // add all dto access rights to existing access rights
            featureEntity.getAccessRights().addAll(
                    feature.getAccessRights().stream().map(AccessRightMapper::mapToAccessRightsEntity)
                            .collect(Collectors.toSet()));
        }
        if (CollectionUtils.isNotEmpty(feature.getPages())) {
            featureEntity.setPages(String.join(", ", feature.getPages().stream().map(Object::toString).collect(Collectors.toList())));
        }
        ZoneId gulfZone = ZoneId.of("Asia/Dubai");
        LocalDateTime localDateTime = LocalDateTime.now(gulfZone);
        featureEntity.setUpdatedAt(localDateTime);
        return featureEntity;
    }
    public static void checkFeaturesParentsDeleteStatus(List<FeatureDto> features) {

        List<String> featureParents = features.stream().map(FeatureDto::getFeatureParent).collect(Collectors.toList());

        List<FeatureEntity> featureEntities = featureRepository.findByFeatureIdIn(featureParents);

        if (ObjectUtils.isEmpty(featureEntities) || featureEntities.stream()
                .anyMatch(featureEntity -> featureEntity.getStatus().equals(Boolean.FALSE))) {
            throw new RecordNotFoundException(MasterConstants.FEATURE_PARENT_ID_INVALID);
        }
    }

    public static void duplicateCheckByFeatureNameAndFeatureLevelAndFeatureParent(FeatureDto feature, String byCondition) {

        String featureParent = "";
        Integer featureLevel = null;
        if (StringUtils.isEmpty(feature.getFeatureParent())) {
            featureParent = null;
            featureLevel = 0;
        } else {
            featureParent = feature.getFeatureParent();
            featureLevel = feature.getFeatureLevel();
        }

        List<FeatureEntity> existingFeatureName = featureRepository.findByFeatureNameAndFeatureLevelAndFeatureParent(feature.getFeatureName(),
                featureLevel, featureParent);

        if (ObjectUtils.isNotEmpty(existingFeatureName)) {
            if ((long) existingFeatureName.size() > 1) {
                throw new DuplicateRecordException();
            }

            if (byCondition.equals("byID") && (long) existingFeatureName.size() == 1 && existingFeatureName.stream()
                    .noneMatch(featureEntity -> featureEntity.getFeatureId().equals(feature.getFeatureId()))) {
                throw new DuplicateRecordException();
            }

            if (byCondition.equals("byName") && (long) existingFeatureName.size() == 1) {
                throw new DuplicateRecordException();
            }
        }

    }

    public static Page<FeatureEntity> getAllFeature(@Nullable Integer page, @Nullable Integer size) {
        return featureRepository.findByStatus(Boolean.TRUE, PageRequest
                .of(ObjectUtils.isNotEmpty(page) ? page.intValue()
                                : MasterConstants.DEFAULT_PAGE,
                        ObjectUtils.isNotEmpty(size) ? size.intValue()
                                : MasterConstants.DEFAULT_PAGE_SIZE, Sort.by(Sort.Direction.DESC, MasterConstants.CREATED_AT)));
    }

    public static void duplicateCheckByFeatureNameAndFeatureLevelAndFeatureParentChild(FeatureDto feature) {

        List<FeatureEntity> existingFeatureName = featureRepository.findByFeatureNameAndFeatureLevelAndFeatureParent(feature.getFeatureName(),
                feature.getFeatureLevel(), feature.getFeatureParent());
        if (ObjectUtils.isNotEmpty(existingFeatureName)) {
            if (existingFeatureName.size() > 1) {
                throw new DuplicateRecordException();
            }

            if (existingFeatureName.size() == 1 && existingFeatureName.stream()
                    .noneMatch(featureEntity -> featureEntity.getFeatureId().equals(feature.getFeatureId()))) {
                throw new DuplicateRecordException();
            }

        }

    }

    public static List<FeatureEntity> findAndDeleteChildFeatures(String parentFeatureId) {
        List<FeatureEntity> childFeatureEntities = featureRepository.findByFeatureParent(parentFeatureId);
        if (ObjectUtils.isNotEmpty(childFeatureEntities)) {
            childFeatureEntities.forEach(feature -> findAndDeleteChildFeatures(feature.getFeatureId()));
        }
        return deleteChildFeatures(childFeatureEntities);
    }
    public static List<FeatureEntity> deleteChildFeatures(List<FeatureEntity> featureEntities) {
        featureEntities.forEach(feature -> {
            ZoneId gulfZone = ZoneId.of("Asia/Dubai");
            LocalDateTime localDateTime = LocalDateTime.now(gulfZone);
            feature.setUpdatedAt(localDateTime);
            feature.setStatus(Boolean.FALSE);
        });
        return featureRepository.saveAll(featureEntities);
    }
    public static void checkFeatureDeleteStatus(FeatureDto feature) {
        Optional<FeatureEntity> featureEntity = featureRepository.findById(feature.getFeatureParent());
        if (featureEntity.isPresent() && featureEntity.get().getStatus().equals(Boolean.FALSE)) {
            throw new RecordNotFoundException(MasterConstants.FEATURE_PARENT_ID_INVALID);
        }
    }

    public static FeatureEntity checkSingleFeatureEntityAccessRightNames(FeatureEntity featureEntity) {

        featureEntity.setAccessRights(checkFeatureEntityAccessRightName(featureEntity.getAccessRights()));

        return featureEntity;
    }
    public static List<FeatureEntity> checkFeatureEntityAccessRightNames(List<FeatureEntity> featureEntities) {

        if (ObjectUtils.isNotEmpty(featureEntities)) {
            featureEntities.forEach(feature -> feature.setAccessRights(checkFeatureEntityAccessRightName(feature.getAccessRights())));
        }

        return featureEntities;
    }

    public static Set<AccessRightEntity> checkFeatureEntityAccessRightName(Set<AccessRightEntity> accessRights) {

        if (ObjectUtils.isNotEmpty(accessRights)) {
            accessRights.forEach(accessRight -> accessRight.setAccessRightName(getFeatureAccessRightName(accessRight.getAccessRightId())));
        }
        return accessRights;
    }
    public static String getFeatureAccessRightName(String accessRightId) {

        Optional<AccessRightEntity> getAccessRightEntity = accessRightRepository.findById(accessRightId);
        if (getAccessRightEntity.isPresent()) {
            return getAccessRightEntity.get().getAccessRightName();
        }
        return "";
    }

    public static void duplicatePostListCheck(List<FeatureDto> listFeatures) {

        List<FeatureDto> duplicates = listFeatures.stream()
                .collect(Collectors.groupingBy(p -> p.getFeatureName() + "-" + p.getFeatureParent(), Collectors.toList())).values().stream()
                .filter(i -> i.size() > 1).flatMap(Collection::stream).collect(Collectors.toList());

        if (ObjectUtils.isNotEmpty(duplicates)) {
            throw new DuplicatePostRecordException();
        }
    }


    public static Sort createSort(FeatureDto featureDto) {
        List<Sort.Order> orders = new ArrayList<>();
        if (!CommonUtil.isNullOrEmpty(featureDto.getFeatureId())) {
            if (featureDto.getFeatureId().equals("ASC")) {
                orders.add(Sort.Order.asc("createdAt"));
            }
            if (featureDto.getFeatureId().equals("DESC")) {
                orders.add(Sort.Order.desc("createdAt"));
            }
        }
        if (!CommonUtil.isNullOrEmpty(featureDto.getStatus())){
            if (featureDto.getStatus().equals(Boolean.TRUE)) {
                orders.add(Sort.Order.desc("status"));
            }
            if (featureDto.getStatus().equals(Boolean.FALSE)) {
                orders.add(Sort.Order.asc("status"));
            }
        }

        if (!CommonUtil.isNullOrEmpty(featureDto.getFeatureName())){
            Utils.addSortOrder(orders, "featureName", featureDto.getFeatureName());
        }
        Utils.addSortOrder(orders, "featureParent", featureDto.getFeatureParent());
        return orders.isEmpty() ? Sort.unsorted() : Sort.by(orders);
    }
}