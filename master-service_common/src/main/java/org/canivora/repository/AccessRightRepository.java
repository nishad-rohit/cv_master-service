package org.canivora.repository;

import org.canivora.entity.AccessRightEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccessRightRepository extends JpaRepository<AccessRightEntity, String>, JpaSpecificationExecutor<AccessRightEntity> {

    Optional<AccessRightEntity> findByAccessRightIdAndStatus(String id, Boolean status);

    boolean existsByAccessRightNameAndStatus(String accessRightName, Boolean status);

    Page<AccessRightEntity> findByStatus(Boolean status, Pageable pageable);
}