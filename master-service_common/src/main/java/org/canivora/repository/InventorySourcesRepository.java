package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.InventorySourcesEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventorySourcesRepository extends JpaRepository<InventorySourcesEntity, String>, JpaSpecificationExecutor<InventorySourcesEntity> {
    List<InventorySourcesEntity> findByContactEmailOrContactNumber(String email, String mobileNo);

    Optional<InventorySourcesEntity> findByInventoryId(String inventoryId);

    @Query("SELECT p FROM InventorySourcesEntity p WHERE " +
            "(LOWER(p.inventoryId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.code) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.name) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.contactEmail) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "CAST(p.priority AS text) LIKE CONCAT('%', :query, '%') OR " +
            "LOWER(p.contactNumber) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.status) LIKE CONCAT(LOWER(:query), '%') OR " +
            "LOWER(p.contactName) LIKE CONCAT('%', LOWER(:query), '%'))")
    Page<InventorySourcesEntity> searchInventorySources(@Param("query") String query, PageRequest pageRequest);
}
