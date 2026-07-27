package org.canivora.specification;

import org.springframework.data.jpa.domain.Specification;
import org.canivora.entity.FeatureEntity;
import org.canivora.utils.CommonUtil;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

public class FeatureSpecification {

    public static Specification<FeatureEntity> filterByFeatureParentAndStatus(String featureParent, Boolean status) {
        return (Root<FeatureEntity> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction(); // Start with a true predicate

            // Add filter for visible (status = true)
            predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("visible"), Boolean.TRUE));

            // Add filter for featureParent if not null or empty
            if (!CommonUtil.isNullOrEmpty(featureParent)) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("featureParent")), "%" + featureParent.toLowerCase() + "%"));
            }

            // Add filter for status if provided
            if (status != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
            }

            return predicate;
        };
    }
}
