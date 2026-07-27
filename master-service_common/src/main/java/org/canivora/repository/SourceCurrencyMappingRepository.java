package org.canivora.repository;

import org.canivora.entity.SourceCurrencyMappingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface SourceCurrencyMappingRepository extends JpaRepository<SourceCurrencyMappingEntity, String>,
        JpaSpecificationExecutor<SourceCurrencyMappingEntity> {
}
