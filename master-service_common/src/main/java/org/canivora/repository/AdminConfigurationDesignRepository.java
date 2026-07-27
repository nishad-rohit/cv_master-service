package org.canivora.repository;

import org.canivora.entity.AdminConfigurationDesignEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdminConfigurationDesignRepository extends JpaRepository<AdminConfigurationDesignEntity, String>  {
}
