package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.canivora.entity.TaxCategoriesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaxCategoriesRepository extends JpaRepository<TaxCategoriesEntity, String>, JpaSpecificationExecutor<TaxCategoriesEntity> {
    Page<TaxCategoriesEntity> findByIsDeleted(Boolean aFalse, PageRequest pageRequest);
    List<TaxCategoriesEntity> findByCodeAndIsDeleted(String code, Boolean aFalse);
    TaxCategoriesEntity findByNameIgnoreCaseAndIsDeleted(String code, Boolean isDeleted);

    @Query("SELECT p FROM TaxCategoriesEntity p WHERE " +
            "(LOWER(p.taxCategoryId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.code) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.name) LIKE CONCAT('%', LOWER(:query), '%'))  AND p.isDeleted = false")
    Page<TaxCategoriesEntity> searchTaxCategory(@Param("query") String query, PageRequest pageRequest);
 }