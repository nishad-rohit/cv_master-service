package org.canivora.repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.canivora.entity.CityEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.canivora.entity.StateEntity;

import java.util.Optional;
@Repository
public interface CityRepository extends JpaRepository<CityEntity, String>, JpaSpecificationExecutor<CityEntity> {
  Optional<CityEntity> findByCityIdAndStatus(String id, Boolean status);
  Page<CityEntity> findByStatus(Boolean status, Pageable pageable);
  @Query("SELECT c FROM CityEntity c WHERE LOWER(c.name) LIKE CONCAT('%', LOWER(:name), '%') AND c.status = true")
  Optional<CityEntity> findByNameContaining(@Param("name") String name);

  Optional<StateEntity> findByStatesStateIdAndStatus(String id, Boolean status);

}