package org.canivora.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.CountryEntity;
import org.canivora.entity.DelieveryStateEntity;

@Repository
public interface DeliverayStateRepository extends JpaRepository<DelieveryStateEntity, String>, JpaSpecificationExecutor<DelieveryStateEntity>{
	List<DelieveryStateEntity> findByCountry(CountryEntity country);
	@Modifying
	@Transactional
	@Query("DELETE FROM DelieveryStateEntity d WHERE d.country = :country")
	void deleteByCountry(@Param("country") CountryEntity country);
	

}
