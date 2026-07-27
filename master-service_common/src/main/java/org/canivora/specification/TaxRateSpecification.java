package org.canivora.specification;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.jpa.domain.Specification;
import org.canivora.entity.TaxCategoriesEntity;
import org.canivora.entity.TaxRateEntity;

import javax.persistence.criteria.Join;
import javax.persistence.criteria.JoinType;
import java.math.BigDecimal;

public class TaxRateSpecification {
    public static Specification<TaxRateEntity> getFilteredSpecification(String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            criteriaQuery.distinct(true);
            return Specification
                    .where(withStatusTrue())
                    .and(withId(query))
                    .or(withIdentifier(query))
                    .or(withZipCode(query))
                    .or(withZipFrom(query))
                    .or(withZipTo(query))
                    .or(withState(query))
                    .or(withCountry(query))
                    .or(withTaxRate(query))
                    .toPredicate(root, criteriaQuery, criteriaBuilder);
        };
    }


    public static Specification<TaxRateEntity> withId(String taxRateId) {
        return (root, query, cb) ->
                StringUtils.isBlank(taxRateId) ? null
                        : cb.like(cb.lower(root.get("taxRateId")), "%" + taxRateId.toLowerCase() + "%");
    }

    public static Specification<TaxRateEntity> withIdentifier(String identifier) {
        return (root, query, cb) ->
                StringUtils.isBlank(identifier) ? null
                        : cb.like(cb.lower(root.get("identifier")), "%" + identifier.toLowerCase() + "%");
    }

    public static Specification<TaxRateEntity> withZipCode(String zipCode) {
        return (root, query, cb) ->
                StringUtils.isBlank(zipCode) ? null
                        : cb.like(root.get("zipCode"), "%" + zipCode  + "%");
    }

    public static Specification<TaxRateEntity> withZipFrom(String zipFrom) {
        return (root, query, cb) ->
                StringUtils.isBlank(zipFrom) ? null
                        : cb.like(root.get("zipFrom"), "%" +  zipFrom  + "%");
    }

    public static Specification<TaxRateEntity> withZipTo(String zipTo) {
        return (root, query, cb) ->
                StringUtils.isBlank(zipTo) ? null
                        : cb.like(root.get("zipTo"), "%" + zipTo  + "%");
    }


    public static Specification<TaxRateEntity> withState(String state) {
        return (root, query, cb) ->
                StringUtils.isBlank(state) ? null
                        : cb.like(cb.lower(root.get("state")), "%" + state.toLowerCase() + "%");
    }
    public static Specification<TaxRateEntity> withCountry(String country) {
        return (root, query, cb) ->
                StringUtils.isBlank(country) ? null
                        : cb.like(cb.lower(root.get("country")), "%" + country.toLowerCase() + "%");
    }

    public static Specification<TaxRateEntity> withTaxRate(String exchangeRate) {
        return (root, query, cb) -> {
            if (containsNonNumeric(exchangeRate)) {
                return null;
            } else {
                BigDecimal rate = new BigDecimal(exchangeRate);
                return cb.equal(root.get("taxRate"), rate);
            }
        };
    }

    private static boolean containsNonNumeric(String str) {
        if (str == null) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return true;
            }
        }
        return false;
    }
    public static Specification<TaxRateEntity> withStatusTrue() {
        return (root, query, cb) -> {
            Join<TaxRateEntity, TaxCategoriesEntity> taxCategoriesJoin = root.join("taxCategories", JoinType.INNER);
            return cb.isFalse(taxCategoriesJoin.get("isDeleted"));
        };
    }
}

