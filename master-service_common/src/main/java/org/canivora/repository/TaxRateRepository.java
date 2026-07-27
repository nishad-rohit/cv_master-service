package org.canivora.repository;

import org.canivora.entity.TaxRateEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaxRateRepository extends JpaRepository<TaxRateEntity, String>, JpaSpecificationExecutor<TaxRateEntity> {
    TaxRateEntity findByIdentifierIgnoreCase(String identifier);

    List<TaxRateEntity> findAllByIdentifierIgnoreCase(String identifier);

}
