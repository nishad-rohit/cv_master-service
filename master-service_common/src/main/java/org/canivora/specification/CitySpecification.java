package org.canivora.specification;

import org.apache.commons.lang3.StringUtils;
import org.canivora.constant.MasterConstants;
import org.canivora.dto.CityDto;
import org.canivora.entity.CityEntity;
import org.canivora.utils.CommonUtil;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import javax.persistence.criteria.*;
import java.util.List;
@Component
public class CitySpecification implements Specification<CityEntity> {


  public static Specification<CityEntity> getFilteredSpecification(CityDto city) {
    return Specification
        .where(withStatus(city.isActive()))
        .and(withName(city.getName()))
        .and(withId(city.getCityId()))
        .and(withCountryId(city.getCountryIds()))
        .and(withCountryCode(city.getCountryCode()))
        .and(withCountryName(city.getCountryName()))
        .and(withCodes(city.getCodes()));
  }

  private static Specification<CityEntity> withId(String cityId) {
    return (root, query, cb) ->
        StringUtils.isBlank(cityId) ? null
            : cb.like(root.get(MasterConstants.CITY_ID), "%" + cityId + "%");
  }

  private static Specification<CityEntity> withCodes(List<String> cityCodes) {
    return (root, query, cb) ->
            CommonUtil.isNullOrEmpty(cityCodes) ? null : cb.in(root.get(MasterConstants.CODE))
                    .value(cityCodes);
  }

  private static Specification<CityEntity> withName(String name) {
    return (root, query, cb) ->
        StringUtils.isBlank(name) ? null
            : cb.like(cb.lower(root.get(MasterConstants.NAME)), "%" + name.toLowerCase() + "%");
  }

  private static Specification<CityEntity> withStatus(Boolean status) {
    return (root, query, cb) ->
        status == null ? cb.equal(root.get(MasterConstants.STATUS), Boolean.TRUE)
            : cb.equal(root.get(MasterConstants.STATUS), status);
  }


  private static Specification<CityEntity> withCountryId(List<String> countryIds) {
    return (root, query, cb) ->
        CommonUtil.isNullOrEmpty(countryIds) ? null : cb.in(
                root.join(MasterConstants.COUNTRY, JoinType.INNER).get(MasterConstants.COUNTRY_ID))
            .value(countryIds);
  }

  private static Specification<CityEntity> withCountryCode(String countryCode) {
    return (root, query, cb) ->
        StringUtils.isBlank(countryCode) ? null : cb.like(cb.lower(
                root.join(MasterConstants.COUNTRY, JoinType.INNER).get(MasterConstants.COUNTRY_ISO_3)),
            countryCode.toLowerCase() + "%");
  }

  private static Specification<CityEntity> withCountryName(String countryName) {
    return (root, query, cb) ->
        StringUtils.isBlank(countryName) ? null : cb.like(
            cb.lower(root.join(MasterConstants.COUNTRY, JoinType.INNER).get(MasterConstants.NAME)),
            "%" + countryName.toLowerCase() + "%");
  }


  @Override
  public Specification<CityEntity> and(Specification<CityEntity> other) {
    return Specification.super.and(other);
  }

  @Override
  public Specification<CityEntity> or(Specification<CityEntity> other) {
    return Specification.super.or(other);
  }

  @Override
  public Predicate toPredicate(Root<CityEntity> root, CriteriaQuery<?> query,
      CriteriaBuilder criteriaBuilder) {
    return null;
  }

}