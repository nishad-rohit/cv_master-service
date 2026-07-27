package org.canivora.repository;

import org.canivora.entity.FeatureClosureEntity;
import org.canivora.entity.FeatureEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public interface FeatureHierarchyRepository extends JpaRepository<FeatureClosureEntity, String> {

    @Query(value = "SELECT fh FROM FeatureClosureEntity fh WHERE fh.ancestor.featureId IN :ancestors ORDER BY fh.depth", nativeQuery = false)
    List<FeatureClosureEntity> findHierarchyEntitiesByAncestors(@Param("ancestors") List<String> ancestors);

    default Map<FeatureEntity, List<FeatureClosureEntity>> findHierarchyEntitiesMapByAncestors(List<String> ancestors) {
        List<FeatureClosureEntity> entities = findHierarchyEntitiesByAncestors(ancestors);
        return entities.stream()
                .collect(Collectors.groupingBy(FeatureClosureEntity::getAncestor));
    }

    @Query(value = "SELECT p.ancestor_id AS parent, " +
            "string_agg(DISTINCT c.descendant_id, ',') AS children " +
            "FROM tbl_feature_closure AS c " +
            "JOIN tbl_feature_closure AS p ON c.ancestor_id = p.ancestor_id " +
            "WHERE c.descendant_id IN (:descendantIds) " +
            "AND p.ancestor_id NOT IN (SELECT tfc.descendant_id FROM tbl_feature_closure tfc) " +
            "GROUP BY p.ancestor_id",
            nativeQuery = true)
    List<Map<String, String>> getAncestorsWithDescendants(@Param("descendantIds") List<String> descendantIds);

}
