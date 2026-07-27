package org.canivora.specification;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import org.canivora.entity.InventorySourcesEntity;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class InventorySourcesSpecification {
    public static Specification<InventorySourcesEntity> searchInventorySources(String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            if (StringUtils.isBlank(query)) {
                return criteriaBuilder.conjunction();
            }

            String searchPattern = "%" + query.toLowerCase() + "%";
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(searchByInventoryId(root, criteriaBuilder, searchPattern));
            predicates.add(searchByCode(root, criteriaBuilder, searchPattern));
            predicates.add(searchByName(root, criteriaBuilder, searchPattern));
            predicates.add(searchByContactEmail(root, criteriaBuilder, searchPattern));
            predicates.add(searchByContactNumber(root, criteriaBuilder, searchPattern));
            predicates.add(searchByStatus(root, criteriaBuilder, searchPattern));
            predicates.add(searchByContactName(root, criteriaBuilder, searchPattern));

            predicates.removeIf(Objects::isNull);

            if (predicates.isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
    }

    private static Predicate searchByInventoryId(Root<InventorySourcesEntity> root, CriteriaBuilder criteriaBuilder, String searchPattern) {
        return createLikePredicate(root, criteriaBuilder, "inventoryId", searchPattern);
    }

    private static Predicate searchByCode(Root<InventorySourcesEntity> root, CriteriaBuilder criteriaBuilder, String searchPattern) {
        return createLikePredicate(root, criteriaBuilder, "code", searchPattern);
    }

    private static Predicate searchByName(Root<InventorySourcesEntity> root, CriteriaBuilder criteriaBuilder, String searchPattern) {
        return createLikePredicate(root, criteriaBuilder, "name", searchPattern);
    }

    private static Predicate searchByContactEmail(Root<InventorySourcesEntity> root, CriteriaBuilder criteriaBuilder, String searchPattern) {
        return createLikePredicate(root, criteriaBuilder, "contactEmail", searchPattern);
    }

    private static Predicate searchByContactNumber(Root<InventorySourcesEntity> root, CriteriaBuilder criteriaBuilder, String searchPattern) {
        return createLikePredicate(root, criteriaBuilder, "contactNumber", searchPattern);
    }

    private static Predicate searchByStatus(Root<InventorySourcesEntity> root, CriteriaBuilder criteriaBuilder, String searchPattern) {
        return createLikePredicate(root, criteriaBuilder, "status", searchPattern);
    }

    private static Predicate searchByContactName(Root<InventorySourcesEntity> root, CriteriaBuilder criteriaBuilder, String searchPattern) {
        return createLikePredicate(root, criteriaBuilder, "contactName", searchPattern);
    }

    private static Predicate createLikePredicate(Root<InventorySourcesEntity> root, CriteriaBuilder criteriaBuilder,
                                                 String fieldName, String searchPattern) {
        try {
            return criteriaBuilder.like(criteriaBuilder.lower(root.get(fieldName)), searchPattern);
        } catch (IllegalArgumentException e) {
            System.out.println("Field not found: " + fieldName);
            return null;
        }
    }

}
