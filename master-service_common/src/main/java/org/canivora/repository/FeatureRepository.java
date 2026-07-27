package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.canivora.entity.FeatureEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface FeatureRepository extends JpaRepository<FeatureEntity, String>, JpaSpecificationExecutor<FeatureEntity> {
    @Query(value = "SELECT f1 from FeatureEntity f1 where f1.featureId=?1")
    Optional<List<FeatureEntity>> getBasedOnFeatureId(String featureId);
     List<FeatureEntity> findByFeatureIdIn(Set<String> ids);
    boolean existsByFeatureNameAndFeatureLevelAndFeatureParent(String featureName, Integer featureLevel, String featureParent);
    boolean existsByFeatureNameAndFeatureLevel(String featureName, Integer featureLevel);
    boolean existsByFeatureParent(String featureId);
    Page<FeatureEntity> findByStatus(Boolean status, Pageable pageable);
    List<FeatureEntity> findByFeatureParent(String featureParent);
    List<FeatureEntity> findByFeatureNameAndFeatureLevelAndFeatureParent(String featureName, Integer featureLevel, String featureParent);
    List<FeatureEntity> findByFeatureIdIn(List<String> featureParents);
    List<FeatureEntity> findByStatus(Boolean status);
    Page<FeatureEntity> findByVisible(Boolean status, Pageable pageable);

    @Query("SELECT p FROM FeatureEntity p WHERE " +
            "(LOWER(p.featureId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.featureName) LIKE CONCAT('%', LOWER(:query), '%') OR " +
       //     "LOWER(CAST(p.featureLevel AS string)) LIKE CONCAT('%', LOWER(:query), '%') OR " +
         //   "LOWER(p.featureParent) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(CAST(p.status AS string)) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.description) LIKE CONCAT('%', LOWER(:query), '%')) AND p.status = true")
    Page<FeatureEntity> searchFeature(String query, PageRequest pageRequest);

}
