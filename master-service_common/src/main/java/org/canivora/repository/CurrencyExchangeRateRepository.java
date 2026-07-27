package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.CurrencyExchangeRateEntity;

@Repository
public interface CurrencyExchangeRateRepository extends JpaRepository<CurrencyExchangeRateEntity, String>,
        JpaSpecificationExecutor<CurrencyExchangeRateEntity> {
    CurrencyExchangeRateEntity findByCurrencyCode(String targetCurrency);
    @Query("SELECT p FROM CurrencyExchangeRateEntity p WHERE " +
            "(LOWER(p.currencyExchangeId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "(COALESCE(CAST(:query AS string), '') <> '' AND CAST(p.rate AS string) = CAST(:query AS string)) OR " +
            "(COALESCE(CAST(:query AS string), '') = '' AND p.rate = :query))")
    Page<CurrencyExchangeRateEntity> searchCurrency(@Param("query") Object query, PageRequest pageRequest);




}
