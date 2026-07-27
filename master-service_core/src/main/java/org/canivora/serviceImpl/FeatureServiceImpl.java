package org.canivora.serviceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.FeatureDto;
import org.canivora.dto.FeatureHierarchyDto;
import org.canivora.entity.FeatureClosureEntity;
import org.canivora.entity.FeatureEntity;
import org.canivora.enums.Domain;
import org.canivora.enums.Error;
import org.canivora.exception.*;
import org.canivora.mapper.FeatureMapper;
import org.canivora.repository.FeatureHierarchyRepository;
import org.canivora.repository.FeatureRepository;
import org.canivora.service.FeatureService;
import org.canivora.specification.FeatureSpecification;
import org.canivora.utils.Utils;
import org.canivora.validation.FeatureValidationUtils;
import org.hibernate.NonUniqueResultException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.canivora.builder.PageDetailsBuilder;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.utils.CommonBuilderUtil;
import org.canivora.utils.CommonRequestWrapperUtil;
import org.canivora.utils.CommonUtil;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeatureServiceImpl implements FeatureService {
    private final FeatureRepository featureRepository;
    private final FeatureHierarchyRepository featureHierarchyRepository;
    private final FeatureValidationUtils featureValidationUtils;

    @Override
    public RequestWrapperDTO<FeatureDto, List<FeatureDto>> addFeature(FeatureDto feature) throws MasterCheckedBusinessException {
        FeatureEntity addedFeatureEntity = new FeatureEntity();
        if (!CommonUtil.isNullOrEmpty(feature) && StringUtils.isNotBlank(feature.getFeatureName())) {

            if (!StringUtils.isEmpty(feature.getFeatureParent())) {
                FeatureMapper.checkFeatureDeleteStatus(feature);
            }

            if (feature.getFeatureLevel() != 0 && CommonUtil.isNullOrEmpty(feature.getFeatureParent())) {
                throw new MandatoryFieldException(MasterConstants.FEATURE_PARENT_ID_MANDATORY);
            }
            if (StringUtils.isNotBlank(feature.getFeatureParent()) && StringUtils.isNotBlank(String.valueOf(feature.getFeatureLevel()))) {
                Optional<FeatureEntity> featureEntity = featureRepository.findById(feature.getFeatureParent());
                if (featureEntity.isEmpty()) {
                    throw new MandatoryFieldException(MasterConstants.FEATURE_PARENT_ID_INVALID);
                }
                if (featureEntity.get().getFeatureId().equalsIgnoreCase(feature.getFeatureParent())) {
                    if (feature.getFeatureLevel() - featureEntity.get().getFeatureLevel() != 1) {
                        throw new MandatoryFieldException(MasterConstants.FEATURE_INVALID_PARENT_LEVEL);
                    }
                    boolean existingFeatureName = featureRepository.existsByFeatureNameAndFeatureLevelAndFeatureParent(feature.getFeatureName(),
                            feature.getFeatureLevel(), feature.getFeatureParent());
                    if (existingFeatureName) {
                        throw new DuplicateRecordException();
                    }
                    if (featureEntity.get().getFeatureLevel().equals(feature.getFeatureLevel())) {
                        throw new RecordNotFoundException();
                    }
                }
            } else {
                boolean existingFeatureName = featureRepository.existsByFeatureNameAndFeatureLevel(feature.getFeatureName(),
                        feature.getFeatureLevel());
                if (existingFeatureName || StringUtils.isNotBlank(feature.getFeatureParent())) {
                    throw new DuplicateRecordException();
                }
                feature.setFeatureParent(null);
            }
            if (CollectionUtils.isNotEmpty(feature.getPages())) {
                featureValidationUtils.validateFeatureType(feature.getPages());
            }
            try {
                if (featureValidationUtils.isValidFeatureAccessRights(feature)) {
                    FeatureEntity featureResponseRequest=  FeatureMapper.mapToFeatureEntity(feature);
                    addedFeatureEntity = featureRepository.save(featureResponseRequest);
                }
            } catch (Exception e) {
                throw new MasterCheckedBusinessException(String.format(Error.ERROR_CREATE.getDescription(), Domain.FEATURE.getDescription()), e,
                        Error.ERROR_CREATE.getCode());
            }
            if (ObjectUtils.isNotEmpty(addedFeatureEntity)) {

                addedFeatureEntity = FeatureMapper.checkSingleFeatureEntityAccessRightNames(addedFeatureEntity);
                 return CommonRequestWrapperUtil.buildRequestWrapper(feature, Domain.FEATURE.getDescription(),
                        Stream.of(FeatureMapper.mapToFeatureDto(addedFeatureEntity)).collect(Collectors.toList()),
                         Domain.FEATURE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_MENU_SUCCESS_MSG));
            } else {
                throw new MasterUncheckedBusinessException(String.format(Error.ERROR_CREATE.getDescription(), Domain.FEATURE.getDescription()),
                        Error.ERROR_CREATE.getCode());
            }
        } else {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(), Error.ERROR_INVALID_REQ.getCode());
        }    }

    @Override
    public RequestWrapperDTO<List<FeatureDto>, List<FeatureDto>> addFeatures(List<FeatureDto> features) {

        if (CollectionUtils.isNotEmpty(features)) {
            FeatureMapper.duplicatePostListCheck(features);
        }

        if (ObjectUtils.isNotEmpty(features)) {
            FeatureMapper.checkFeaturesParentsDeleteStatus(features);
        }

        if (CollectionUtils.isNotEmpty(features) && features.stream().allMatch(f -> StringUtils.isNoneBlank(f.getFeatureName()))) {
            features.forEach(e -> {

                if (ObjectUtils.isNotEmpty(e)) {
                    FeatureMapper.duplicateCheckByFeatureNameAndFeatureLevelAndFeatureParent(e, "byName");
                }

                if (e.getFeatureLevel() != 0 && CommonUtil.isNullOrEmpty(e.getFeatureParent())) {
                    throw new MandatoryFieldException(MasterConstants.FEATURE_PARENT_ID_MANDATORY);
                }

                if (StringUtils.isNotBlank(e.getFeatureParent()) && StringUtils.isNotBlank(String.valueOf(e.getFeatureLevel()))) {

                    Optional<FeatureEntity> featureEntity = featureRepository.findById(e.getFeatureParent());
                    if (featureEntity.isEmpty() || featureEntity.get().getStatus().equals(Boolean.FALSE)) {
                        throw new MandatoryFieldException(MasterConstants.FEATURE_PARENT_ID_INVALID);
                    }

                    if (featureEntity.get().getFeatureId().equalsIgnoreCase(e.getFeatureParent())) {
                        if ((e.getFeatureLevel()) - featureEntity.get().getFeatureLevel() != 1) {
                            throw new MandatoryFieldException(MasterConstants.FEATURE_INVALID_PARENT_LEVEL);
                        }

                        if (featureEntity.get().getFeatureLevel().equals(e.getFeatureLevel())) {
                            throw new RecordNotFoundException();
                        }
                    }
                } else {
                    e.setFeatureParent(null);
                }
            });
            Function<List<FeatureDto>, List<FeatureEntity>> featureEntity = FeatureMapper::mapToFeatureEntity;
            List<FeatureEntity> featureEntities = featureRepository.saveAll(
                    featureEntity.apply(features));
            if (CollectionUtils.isNotEmpty(featureEntities)) {

                featureEntities = FeatureMapper.checkFeatureEntityAccessRightNames(featureEntities);
                 return CommonRequestWrapperUtil.buildRequestWrapper(features, Domain.FEATURE.getDescription(),
                        featureEntities.stream().map(FeatureMapper::mapToFeatureDto).collect(Collectors.toList()),
                         Domain.FEATURE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.ADDED_MENU_SUCCESS_MSG));

            } else {
                throw new MasterUncheckedBusinessException( Error.ERROR_CREATE.getCode(), String.format(Error.ERROR_CREATE.getDescription(),
                        Domain.FEATURE.getDescription()));
            }
        } else {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<String, List<FeatureDto>> getFeatureById(String featureId) {
        if (StringUtils.isNotBlank(featureId)) {
            Optional<List<FeatureEntity>> featureEntity = featureRepository.getBasedOnFeatureId(featureId);
            if (featureEntity.isPresent()) {
                 return CommonRequestWrapperUtil.buildRequestWrapper(featureId, Domain.FEATURE.getDescription(),
                        featureEntity.get().stream().filter(featureEntity1 -> featureEntity1.getStatus().equals(Boolean.TRUE))
                                .map(FeatureMapper::mapToFeatureDto).collect(Collectors.toList()),
                         Domain.FEATURE.getDescription(), Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
            } else {
                throw new NoRecordsFoundException();
            }
        } else {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<FeatureDto>> getAllFeatures(Integer page, Integer size) {
        Page<FeatureEntity> featureEntities = featureRepository.findByStatus(Boolean.TRUE, Utils.getPageRequest(page, size,
                MasterConstants.CREATED_AT));
        if (featureEntities.hasContent()) {
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(featureEntities);

            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.FEATURE.getDescription(),
                    featureEntities.stream().filter(featureEntity -> featureEntity.getStatus().equals(Boolean.TRUE))
                            .map(FeatureMapper::mapToFeatureDto).collect(Collectors.toList()), Domain.FEATURE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);

        } else {
            throw new NoRecordsFoundException();
        }
    }

    @Override
    public RequestWrapperDTO<FeatureDto, List<FeatureDto>> updateFeatures(FeatureDto featureDto) throws MasterCheckedBusinessException {
        if (StringUtils.isBlank(featureDto.getFeatureId())) {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }

        Optional<FeatureEntity> featureEntityOpt = featureRepository.findById(featureDto.getFeatureId());
        if (featureEntityOpt.isEmpty()) {
            throw new NoRecordsFoundException();
        }
        FeatureEntity featureEntity = featureEntityOpt.get();

        try {
            if (!StringUtils.isEmpty(featureDto.getFeatureParent()) && featureDto.getFeatureLevel() != null) {
                Optional<FeatureEntity> featureParentEntityOpt = featureRepository.findById(featureDto.getFeatureParent());
                if (featureParentEntityOpt.isPresent()) {
                     boolean existingFeatureParent = featureRepository.existsByFeatureParent(featureDto.getFeatureId());
                    if (existingFeatureParent) {
                        throw new MandatoryFieldException(MasterConstants.FEATURE_CHILD_LEVEL_UPDATE_SUCCEEDING);
                    }
                } else {
                    throw new NoRecordsFoundException();
                }
            }

            if (CollectionUtils.isNotEmpty(featureDto.getPages())) {
                featureValidationUtils.validateFeatureType(featureDto.getPages());
            }

           /* if (StringUtils.isNotEmpty(featureEntity.getFeatureParent()) && StringUtils.isEmpty(featureDto.getFeatureParent())) {
                featureDto.setFeatureParent(featureEntity.getFeatureParent());
            }*/

            if (featureEntity.getFeatureLevel() > 0) {
                featureDto.setFeatureLevel(featureEntity.getFeatureLevel());
            }

            if (!CommonUtil.isNullOrEmpty(featureDto.getStatus())) {
                featureEntity.setStatus(featureDto.getStatus());
             }

            FeatureMapper.duplicateCheckByFeatureNameAndFeatureLevelAndFeatureParentChild(featureDto);

            FeatureEntity updatedFeature = new FeatureEntity();
            if (featureValidationUtils.isValidFeatureAccessRights(featureDto)) {
                updatedFeature.setFeatureLevel(featureDto.getFeatureLevel());
            }
            updatedFeature = featureRepository.save(FeatureMapper.compareToUpdateFeature(featureDto, featureEntity));

            if (ObjectUtils.isNotEmpty(updatedFeature)) {
                return CommonRequestWrapperUtil.buildRequestWrapper(featureDto, Domain.FEATURE.getDescription(),
                        Stream.of(FeatureMapper.mapToFeatureDto(updatedFeature)).collect(Collectors.toList()), Domain.FEATURE.getDescription(),
                        Utils.getStatus(HttpStatus.OK, MasterConstants.UPDATED_MENU_SUCCESS_MSG));
            } else {
                throw new MasterUncheckedBusinessException(Error.ERROR_UPDATE.getCode(), String.format(Error.ERROR_UPDATE.getDescription(),
                        Domain.FEATURE.getDescription()));
            }
        } catch (NonUniqueResultException e) {
            throw new MasterUncheckedBusinessException(Error.ERROR_UPDATE.getCode(), String.format(Error.ERROR_UPDATE.getDescription(),
                    Domain.FEATURE.getDescription()));
        } catch (Exception e) {
            throw new MasterCheckedBusinessException(Error.ERROR_UPDATE.getCode(), String.format(Error.ERROR_UPDATE.getDescription(),
                    Domain.FEATURE.getDescription()));
        }
    }


    @Override
    public RequestWrapperDTO<String, Object> deleteFeature(String featureId) {
        if (StringUtils.isNotBlank(featureId)) {
            Optional<FeatureEntity> featureEntity = featureRepository.findById(featureId);
            if (featureEntity.isPresent()) {
                FeatureMapper.findAndDeleteChildFeatures(featureId);
                ZoneId gulfZone = ZoneId.of("Asia/Dubai");
                LocalDateTime localDateTime = LocalDateTime.now(gulfZone);
                featureEntity.get().setUpdatedAt(localDateTime);
                featureEntity.get().setStatus(Boolean.FALSE);
                FeatureEntity deletedFeature = featureRepository.save(featureEntity.get());
                featureRepository.delete(deletedFeature);
                if (ObjectUtils.isNotEmpty(deletedFeature)) {
                     return CommonRequestWrapperUtil.buildRequestWrapper(featureId, Domain.FEATURE.getDescription(),
                            null, Domain.FEATURE.getDescription(), Utils.getStatus(HttpStatus.OK,
                                     MasterConstants.DELETE_FEATURE_SUCCESS_MSG));
                } else {
                    throw new MasterUncheckedBusinessException(Error.ERROR_DELETE.getCode(),
                            String.format(Error.ERROR_DELETE.getDescription(), Domain.FEATURE.getDescription()));
                }
            } else {
                throw new RecordNotFoundException();
            }
        } else {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getCode(), Error.ERROR_INVALID_REQ.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<FeatureDto>> getFeaturesByIds(Set<String> feature) {
        if (CollectionUtils.isNotEmpty(feature)) {
            List<FeatureEntity> featureEntities = featureRepository.findByFeatureIdIn(feature);
            return CommonRequestWrapperUtil.buildRequestWrapper(feature, Domain.FEATURE.getDescription(),
                    featureEntities.stream()
                            .map(FeatureMapper::mapToFeatureDto).collect(Collectors.toList()), Domain.FEATURE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

        } else {
            throw new MasterUncheckedBusinessException(Error.ERROR_INVALID_REQ.getDescription(),
                    Error.ERROR_INVALID_REQ.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<FeatureHierarchyDto, FeatureHierarchyDto> getFeatureHierarchies(FeatureHierarchyDto featureHierarchy) {
        List<Map<String, String>> parentChildFeatureList = featureHierarchyRepository.getAncestorsWithDescendants(featureHierarchy.getFeatureIds());
        Map<String, String> parentChildFeatureMap = parentChildFeatureList.stream()
                .collect(Collectors.toMap(
                        map -> map.get("parent"),
                        map -> map.get("children")
                ));
        Map<FeatureEntity, List<FeatureClosureEntity>> rootParentAllChildrenMap =
                featureHierarchyRepository.findHierarchyEntitiesMapByAncestors(new ArrayList<>(parentChildFeatureMap.keySet()));
        Map<FeatureEntity, Map<String, FeatureClosureEntity>> rootFeatureSubFeaturesMap = new HashMap<>();
        for (Map.Entry<FeatureEntity, List<FeatureClosureEntity>> rootFeatureClosureEntities : rootParentAllChildrenMap.entrySet()) {
            List<FeatureClosureEntity> featureClosures = rootFeatureClosureEntities.getValue();
            Map<String, FeatureClosureEntity> featureHierarchiesMap = new HashMap<>();
            for (FeatureClosureEntity featureClosureEntity : featureClosures) {
                featureHierarchiesMap.put(featureClosureEntity.getDescendant().getFeatureId(), featureClosureEntity);
            }
            rootFeatureSubFeaturesMap.put(rootFeatureClosureEntities.getKey(), featureHierarchiesMap);
        }

        //constructing the response
        List<FeatureDto> rootFeatures = new ArrayList<>();
        //temp map for keep any feature, key as feature id and value as the feature dto
        Map<String, FeatureDto> featureMap = new HashMap<>();

        for (Map.Entry<FeatureEntity, Map<String, FeatureClosureEntity>> rootFeatureClosure : rootFeatureSubFeaturesMap.entrySet()) {

            FeatureDto rootFeature = FeatureMapper.mapToFeatureDTO(rootFeatureClosure.getKey());
            String[] leafLevelFeatureIds = parentChildFeatureMap.get(rootFeatureClosure.getKey().getFeatureId()).split(",");

            for (String leafFeatureId : leafLevelFeatureIds) {

                FeatureDto parentFeature = null;
                //featureEntity will be leaf level and upper level children, but not be root level
                FeatureEntity featureEntity = rootFeatureClosure.getValue().get(leafFeatureId).getDescendant();

                while (!rootFeatureClosure.getKey().getFeatureId().equals(featureEntity.getFeatureParent())) {

                    FeatureDto feature = FeatureMapper.mapToFeatureDTO(featureEntity);
                    //assigning the immediate parent
                    featureEntity = rootFeatureClosure.getValue().get(featureEntity.getFeatureParent()).getDescendant();
                    //getting feature parent
                    if (featureMap.containsKey(featureEntity.getFeatureId())) {
                        parentFeature = featureMap.get(featureEntity.getFeatureId());
                    } else {
                        parentFeature = FeatureMapper.mapToFeatureDTO(featureEntity);
                    }

                    parentFeature.getChildren().add(feature);
                    featureMap.put(parentFeature.getFeatureId(), parentFeature);
                }

                //if parent is root parent
                if (rootFeatureClosure.getKey().getFeatureId().equalsIgnoreCase(featureEntity.getFeatureParent())) {
                    rootFeature.getChildren().add(FeatureMapper.mapToFeatureDTO(featureEntity));
                }
            }
            rootFeatures.add(rootFeature);
        }
         return CommonRequestWrapperUtil.buildRequestWrapper(featureHierarchy, Domain.FEATURE.getDescription(),
                FeatureHierarchyDto.builder().features(rootFeatures).build(), Domain.FEATURE.getDescription(),
                 Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));

    }

    @Override
    public RequestWrapperDTO<String, FeatureDto> findFeatureByFeatureId(String featureId) {
        if (!CommonUtil.isNullOrEmpty(featureId)) {
            FeatureEntity featureEntities = featureRepository.findById(featureId).orElseThrow(RecordNotFoundException::new);
            return CommonRequestWrapperUtil.buildRequestWrapper(featureId, Domain.FEATURE.getDescription(),
                    FeatureMapper.mapToFeatureDto(featureEntities), Domain.FEATURE.getDescription(), Utils.getStatus(HttpStatus.OK,
                            MasterConstants.SUCCESS));
        } else {
            throw new MasterUncheckedBusinessException(String.format(Error.ERROR_NOT_EXIST.getDescription(),
                    Domain.FEATURE.getDescription()), Error.ERROR_NOT_EXIST.getCode());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<FeatureDto>> getAllFeature() {
        try {
        List<FeatureEntity> featureEntities = featureRepository.findByStatus(Boolean.TRUE);
        if (CommonUtil.isNullOrEmpty(featureEntities)){
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
        return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.FEATURE.getDescription(),
                    featureEntities.stream()
                            .map(FeatureMapper::mapToFeatureDto).collect(Collectors.toList()), Domain.FEATURE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS));
        } catch (Exception e)
        {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<FeatureDto>> searchFeatures(String query, FeatureDto featureDto, Integer page, Integer size) {
         Page<FeatureEntity> roleEntities= featureRepository.searchFeature(query,
        		 PageRequest.of(page, size, FeatureMapper.createSort(featureDto)));
        if (roleEntities.hasContent()) {
            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(roleEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.FEATURE.getDescription(),
                    roleEntities.stream().filter(featureEntity -> featureEntity.getStatus().equals(Boolean.TRUE))
                            .map(FeatureMapper::mapToFeatureDto).collect(Collectors.toList()), Domain.FEATURE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);

        } else {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<FeatureDto, List<FeatureDto>> sortFeature(FeatureDto featureDto, int page, int size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Page<FeatureEntity> featureEntities = featureRepository.findByVisible(Boolean.TRUE, PageRequest.of(page, size,
                    FeatureMapper.createSort(featureDto)));
            if (featureEntities.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<FeatureDto> featureDtos = featureEntities.stream()
                    .filter(featureEntity -> featureEntity.getVisible().equals(Boolean.TRUE))
                    .map(FeatureMapper::mapToFeatureDto).collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(featureDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(featureEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(featureDto, Domain.FEATURE.getDescription(),
                    featureDtos, Domain.FEATURE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }

    @Override
    public RequestWrapperDTO<Object, List<FeatureDto>> filterFeature(String parentId, Boolean status, Integer page, Integer size) {
        try {
            if (CommonUtil.isNullOrEmpty(page) || CommonUtil.isNullOrEmpty(size)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            Specification<FeatureEntity> featureEntitySpecification= FeatureSpecification.filterByFeatureParentAndStatus(parentId, status);

            Page<FeatureEntity> featureEntities = featureRepository.findAll(featureEntitySpecification,
                    Utils.getPageRequest(page, size, MasterConstants.CREATED_AT));
            if (featureEntities.isEmpty()) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }
            List<FeatureDto> featureDtos = featureEntities.stream()
                    .filter(featureEntity -> featureEntity.getVisible().equals(Boolean.TRUE))
                    .map(FeatureMapper::mapToFeatureDto).collect(Collectors.toList());
            if (CommonUtil.isNullOrEmpty(featureDtos)) {
                throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
            }

            PageDetailsBuilder pageDetails = CommonBuilderUtil.buildPageDetailsBuilder(featureEntities);
            return CommonRequestWrapperUtil.buildRequestWrapper(null, Domain.FEATURE.getDescription(),
                    featureDtos, Domain.FEATURE.getDescription(),
                    Utils.getStatus(HttpStatus.OK, MasterConstants.SUCCESS), pageDetails);
        } catch (Exception e) {
            throw new RecordNotFoundException(Error.ERROR_NO_RECORD.getDescription());
        }
    }


}
