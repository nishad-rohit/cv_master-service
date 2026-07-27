package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.CurrencyEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface CurrencyRepository extends JpaRepository<CurrencyEntity, String>, JpaSpecificationExecutor<CurrencyEntity> {

  Optional<CurrencyEntity> findByCurrencyIdAndStatus(String id, Boolean status);
   List<CurrencyEntity> findByStatus(Boolean status);

  List<CurrencyEntity> findByStatus(Boolean status, Sort sort);
  Page<CurrencyEntity> findByStatus(Boolean status, PageRequest pageRequest);

   List<CurrencyEntity> findByCodeAndStatus(String currencyName, Boolean status);
    List<CurrencyEntity> findByNameIgnoreCaseAndStatus(String currencyName, Boolean status);
  List<CurrencyEntity> findByCode(String code);
  @Query("SELECT p FROM CurrencyEntity p WHERE " +
          "(LOWER(p.currencyId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
          "LOWER(p.code) LIKE CONCAT('%', LOWER(:query), '%') OR " +
          "CAST(p.status AS string) LIKE CONCAT('%', LOWER(:query), '%') OR " +
          "LOWER(p.symbol) LIKE CONCAT('%', LOWER(:query), '%') OR " +
          "LOWER(p.name) LIKE CONCAT('%', LOWER(:query), '%') AND p.status=true)")
  Page<CurrencyEntity> searchCurrency(@Param("query") String query, PageRequest pageRequest);
}

