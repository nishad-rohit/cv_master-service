package org.canivora.specification;

import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.Currency;
import org.canivora.entity.CurrencyEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import javax.persistence.criteria.*;
@Component
public class CurrencySpecification implements Specification<CurrencyEntity> {

  /**
   * Gets currencies based on the filter criteria
   *
   * @param currency
   * @return
   */
  public static Specification<CurrencyEntity> getFilteredSpecification(Currency currency) {
    return Specification
        .where(withStatus(currency.isActive()))
        .and(withName(currency.getName()))
        .and(withId(currency.getCurrencyId()))
        .and(withCode(currency.getCode()))
        .and(withCountryCode(currency.getCountryCode()))
        .and(withCountryName(currency.getCountryName()));
  }

  public static Specification<CurrencyEntity> withStatus(Boolean status) {
    return (root, query, cb) ->
        status == null ? cb.equal(root.get(MasterConstants.STATUS), Boolean.TRUE)
            : cb.equal(root.get(MasterConstants.STATUS), status);
  }

  public static Specification<CurrencyEntity> withName(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null
            : cb.like(cb.lower(root.get(MasterConstants.NAME)), "%" + name.toLowerCase() + "%");
  }

  public static Specification<CurrencyEntity> withCode(String code) {
    return (root, query, cb) ->
        StringUtils.isBlank(code) ? null
            : cb.like(cb.lower(root.get(MasterConstants.CODE)), code.toLowerCase() + "%");
  }

  public static Specification<CurrencyEntity> withId(String currencyId) {
    return (root, query, cb) ->
        StringUtils.isBlank(currencyId) ? null
            : cb.like(root.get(MasterConstants.CURRENCY_ID), currencyId + "%");
  }

  public static Specification<CurrencyEntity> withCountryCode(String countryCode) {
    return (root, query, cb) ->
        StringUtils.isBlank(countryCode) ? null : cb.equal(
            root.join(MasterConstants.COUNTRIES, JoinType.INNER).get(MasterConstants.NUMERIC_CODE),
            countryCode);

  }

  public static Specification<CurrencyEntity> withCountryName(String countryName) {
    return (root, query, cb) -> {
      query.distinct(true);
      return StringUtils.isBlank(countryName) ? null
          : cb.like(root.join(MasterConstants.COUNTRIES, JoinType.INNER).get(MasterConstants.NAME),
              countryName + "%");
    };
  }

  @Override
  public Specification<CurrencyEntity> and(Specification<CurrencyEntity> other) {
    return Specification.super.and(other);
  }

  @Override
  public Specification<CurrencyEntity> or(Specification<CurrencyEntity> other) {
    return Specification.super.or(other);
  }

  @Override
  public Predicate toPredicate(Root<CurrencyEntity> root, CriteriaQuery<?> query,
      CriteriaBuilder criteriaBuilder) {
    return null;
  }
}
