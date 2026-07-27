package org.canivora.specification;

import org.springframework.data.jpa.domain.Specification;
import org.canivora.entity.MenuEntity;
import org.canivora.enums.Status;

import javax.persistence.criteria.Predicate;

public class MenuSpecification {

    public static Specification<MenuEntity> filterByPositionAndStatus(Integer position, Status status) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();

            // Add position filter if position is provided
            if (position != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("position"), position));
            }

            // Add status filter
            if (status != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
            }

            return predicate;
        };
    }
}
