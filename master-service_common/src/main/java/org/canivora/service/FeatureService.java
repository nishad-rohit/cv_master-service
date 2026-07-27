package org.canivora.service;

import org.canivora.exception.MasterCheckedBusinessException;
import org.springframework.lang.Nullable;
import org.canivora.dto.FeatureDto;
import org.canivora.dto.FeatureHierarchyDto;
import org.canivora.dto.RequestWrapperDTO;

import java.util.List;
import java.util.Set;

public interface FeatureService {

    RequestWrapperDTO<FeatureDto, List<FeatureDto>> addFeature(FeatureDto feature) throws MasterCheckedBusinessException;
    RequestWrapperDTO<List<FeatureDto>, List<FeatureDto>> addFeatures(List<FeatureDto> features);
    RequestWrapperDTO<String, List<FeatureDto>> getFeatureById(String featureId);
    RequestWrapperDTO<Object, List<FeatureDto>> getAllFeatures(@Nullable Integer page, @Nullable Integer size);
    RequestWrapperDTO<FeatureDto, List<FeatureDto>> updateFeatures(FeatureDto feature) throws MasterCheckedBusinessException;
    RequestWrapperDTO<String, Object> deleteFeature(String featureId);
    RequestWrapperDTO<Object, List<FeatureDto>> getFeaturesByIds(Set<String> feature);
    RequestWrapperDTO<FeatureHierarchyDto, FeatureHierarchyDto> getFeatureHierarchies(FeatureHierarchyDto featureHierarchy);
    RequestWrapperDTO<String, FeatureDto> findFeatureByFeatureId(String featureId);
    RequestWrapperDTO<Object, List<FeatureDto>> getAllFeature();

    RequestWrapperDTO<Object, List<FeatureDto>> searchFeatures(String query, FeatureDto featureDto, @Nullable Integer page, @Nullable Integer size);

    RequestWrapperDTO<FeatureDto, List<FeatureDto>> sortFeature(FeatureDto featureDto, int page, int size);

    RequestWrapperDTO<Object, List<FeatureDto>> filterFeature(String parentId, Boolean status, Integer page, Integer size);
}