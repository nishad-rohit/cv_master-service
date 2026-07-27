package org.canivora.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.canivora.entity.CountryEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface CountryRepository extends JpaRepository<CountryEntity, String>, JpaSpecificationExecutor<CountryEntity> {
	  Optional<CountryEntity> findByCountryIdAndStatus(String id, Boolean status);
	  List<CountryEntity> findByStatus(Boolean status, Sort sort);
	  Boolean existsByNameAndStatus(String name, Boolean status);
	  CountryEntity findByStatesStateId(String id);

	 List<CountryEntity> findByCurrencyCurrencyId(String id);
	 List<CountryEntity> findByIsDelieverableAndStatus(Boolean flag, Boolean status, Sort sort);
	 CountryEntity findByIso2(String countryIsoCode);

}