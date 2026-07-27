package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.FlatRateEntity;

import java.util.List;

@Repository
public interface FlatRateRepository extends JpaRepository<FlatRateEntity, String>, JpaSpecificationExecutor<FlatRateEntity> {
    
     List<FlatRateEntity> findByStateEntityIgnoreCase(String stateId);

     @Query(value = "SELECT * FROM am_master_service.tbl_flat_rates f JOIN am_master_service.tbl_cities_flat c ON f.flat_id = c.flat_id"
     		+ " WHERE LOWER(c.city) IN :searchTerms OR LOWER(f.flat_id) IN :searchTerms", nativeQuery = true)
     List<FlatRateEntity> findByCityOrFlatId(@Param("searchTerms") List<String> searchTerms);


     @Query(value = "SELECT f.* FROM am_master_service.tbl_flat_rates f " +
             "JOIN am_master_service.tbl_cities_flat c ON f.flat_id = c.flat_id " +
             "WHERE c.city like :cityIds", nativeQuery = true)
List<FlatRateEntity> findByCityIds(@Param("cityIds") List<String> cityIds);
     
     @Query("SELECT f FROM FlatRateEntity f WHERE " +
    	       "(LOWER(f.flatId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
    	       "LOWER(f.title) LIKE CONCAT('%', LOWER(:query), '%') OR " +
    	       "LOWER(f.description) LIKE CONCAT('%', LOWER(:query), '%') OR " +
    	       "LOWER(f.locale) LIKE CONCAT('%', LOWER(:query), '%') OR " +
    	       "LOWER(f.country) LIKE CONCAT('%', LOWER(:query), '%') OR " +
    	       "LOWER(f.stateEntity) LIKE CONCAT('%', LOWER(:query), '%') OR " +
    	       "LOWER(f.channel) LIKE CONCAT('%', LOWER(:query), '%'))")
    	Page<FlatRateEntity> searchFlatRate(@Param("query") String query, PageRequest pageRequest);
     
     @Query(value = "SELECT f.* FROM am_master_service.tbl_flat_rates f " +
             "JOIN am_master_service.tbl_cities_flat c ON f.flat_id = c.flat_id " +
             "WHERE c.city like :cityName", nativeQuery = true)
     List<FlatRateEntity> findByCityContainingIgnoreCase(String cityName);




}
/*
    @Query(value = "SELECT fh FROM FeatureClosureEntity fh WHERE fh.ancestor.featureId IN :ancestors ORDER BY fh.depth", nativeQuery = false)
    List<FeatureClosureEntity> findHierarchyEntitiesByAncestors(@Param("ancestors") List<String> ancestors);
 */