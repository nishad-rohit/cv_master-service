package org.canivora.specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.canivora.dto.FlatRateDto;
import org.canivora.entity.FlatRateEntity;
import org.canivora.enums.FlatRateType;
import org.canivora.enums.Status;

@Component
public class FlatRateSpecification{

	public static Specification<FlatRateEntity> getAttributeByFilter(FlatRateDto filterDto) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();
            
            
            if (filterDto.getCountry() != null ) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.equal(root.join("stateEntity").join("country").get("name"), filterDto.getCountry()));
            }

            if (filterDto.getStateId() != null ) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.equal(root.join("stateEntity").get("name"), filterDto.getStateId()));
            }

            if (filterDto.getStatus() != null ) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.equal(root.get("status"), filterDto.getStatus()));
                
            }
            
            if (filterDto.getRateFrom() == null && filterDto.getRateTo() == null) {
                return predicate;
            }
            BigDecimal from = filterDto.getRateFrom();
            BigDecimal to = filterDto.getRateTo();
         //   Join<FlatRateEntity, FlatRateEntity> orderJoin = root.join("flatId", JoinType.INNER);
            if (from != null && to != null) {
            	predicate =  criteriaBuilder.and(predicate, criteriaBuilder.between(root.get("rate"), from, to));
            } else if (from != null) {
            	predicate =  criteriaBuilder.and(predicate, criteriaBuilder.greaterThanOrEqualTo(root.get("rate"), from));
            } else {
            	predicate =  criteriaBuilder.and(predicate, criteriaBuilder.lessThanOrEqualTo(root.get("rate"), to));
            }
          return predicate;
        };
    }


    public static Specification<FlatRateEntity> searchFlatRate(String searchParam) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (searchParam != null && !searchParam.trim().isEmpty()) {
                String exactSearchParam = searchParam.trim();

                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.equal(root.get("flatId"), exactSearchParam),
                        criteriaBuilder.equal(root.get("title"), exactSearchParam),
                        criteriaBuilder.equal(root.get("description"), exactSearchParam),
                        criteriaBuilder.equal(root.get("locale"), exactSearchParam),
                        criteriaBuilder.equal(root.get("channel"), exactSearchParam)
                ));

                // Exact match for rate
                try {
                    BigDecimal rateValue = new BigDecimal(searchParam);
                    predicates.add(criteriaBuilder.equal(root.get("rate"), rateValue));
                } catch (NumberFormatException e) {
                    predicates.add(criteriaBuilder.conjunction());
                }

                // Exact match for FlatRateType
                try {
                    FlatRateType flatRateType = FlatRateType.valueOf(searchParam.toUpperCase());
                    predicates.add(criteriaBuilder.equal(root.get("flatType"), flatRateType));
                } catch (IllegalArgumentException e) {
                    predicates.add(criteriaBuilder.conjunction());
                }

                // Exact match for Status
                try {
                    Status status = Status.valueOf(searchParam.toUpperCase());
                    predicates.add(criteriaBuilder.equal(root.get("status"), status));
                } catch (IllegalArgumentException e) {
                    predicates.add(criteriaBuilder.conjunction());
                }
            }

            return criteriaBuilder.or(predicates.toArray(new Predicate[0]));
        };
    }
}
