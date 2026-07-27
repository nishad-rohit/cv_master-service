package org.canivora.specification;

import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.Country;
import org.canivora.entity.CountryEntity;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import javax.persistence.criteria.*;
@Component
public class CountrySpecification implements Specification<CountryEntity> {

  public static Specification<CountryEntity> getFilteredSpecification(Country country) {
    return Specification
        .where(withStatus(country.isActive()))
        .and(withName(country.getCountryName()))
        .and(withId(country.getCountryId()))
        .and(withNumericCode(country.getNumericCode()))
        .and(withCurrencyName(country.getCurrencyName()))
        .and(withCurrencyCode(country.getCurrencyCode()))
        .and(withRegion(country.getRegion()))
        .and(withCapital(country.getCapital()));
  }

  public static Specification<CountryEntity> withStatus(Boolean status) {
    return (root, query, cb) ->
        status == null ? cb.equal(root.get(MasterConstants.STATUS), Boolean.TRUE)
            : cb.equal(root.get(MasterConstants.STATUS), status);
  }

  public static Specification<CountryEntity> withName(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null
            : cb.like(cb.lower(root.get(MasterConstants.NAME)), "%" + name.toLowerCase() + "%");
  }

  public static Specification<CountryEntity> withId(String countryId) {
    return (root, query, cb) ->
        StringUtils.isBlank(countryId) ? null
            : cb.like(root.get(MasterConstants.COUNTRY_ID), "%" + countryId + "%");
  }

  public static Specification<CountryEntity> withCapital(String capital) {
    return (root, query, cb) ->
        StringUtils.isBlank(capital) ? null : cb.like(cb.lower(root.get(MasterConstants.CAPITAL)),
            "%" + capital.toLowerCase() + "%");
  }

  public static Specification<CountryEntity> withRegion(String region) {
    return (root, query, cb) ->
        StringUtils.isBlank(region) ? null
            : cb.like(cb.lower(root.get(MasterConstants.REGION)), "%" + region.toLowerCase() + "%");
  }

  public static Specification<CountryEntity> withNumericCode(String numericCode) {
    return (root, query, cb) ->
        StringUtils.isBlank(numericCode) ? null
            : cb.like(root.get(MasterConstants.NUMERIC_CODE), numericCode + "%");
  }

  public static Specification<CountryEntity> withCurrencyCode(String currencyCode) {
    return (root, query, cb) ->
        StringUtils.isBlank(currencyCode) ? null : cb.equal(
            root.join(MasterConstants.CURRENCY, JoinType.INNER).get(MasterConstants.CODE),
            currencyCode);

  }

  public static Specification<CountryEntity> withCurrencyName(String currencyName) {
    return (root, query, cb) -> {
      query.distinct(true);
      return StringUtils.isBlank(currencyName) ? null : cb.like(
          cb.lower(root.join(MasterConstants.CURRENCY, JoinType.INNER).get(MasterConstants.NAME)),
          "%" + currencyName.toLowerCase() + "%");
    };
  }

  @Override
  public Specification<CountryEntity> and(Specification<CountryEntity> other) {
    return Specification.super.and(other);
  }

  @Override
  public Specification<CountryEntity> or(Specification<CountryEntity> other) {
    return Specification.super.or(other);
  }

  @Override
  public Predicate toPredicate(Root<CountryEntity> root, CriteriaQuery<?> query,
      CriteriaBuilder criteriaBuilder) {
    return null;
  }

}
