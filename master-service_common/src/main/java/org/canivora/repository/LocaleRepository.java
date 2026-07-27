package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.canivora.entity.LocaleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

import javax.transaction.Transactional;

@Repository
public interface LocaleRepository extends JpaRepository<LocaleEntity, String>, JpaSpecificationExecutor<LocaleEntity> {
    List<LocaleEntity> findByCodeAndIsDeleted(String code, Boolean aFalse);
    List<LocaleEntity> findByNameAndIsDeleted(String code, Boolean aFalse);
    List<LocaleEntity> findByIsDeleted(Boolean aFalse);
    Page<LocaleEntity> findByIsDeleted(Boolean aFalse, PageRequest pageRequest);
    List<LocaleEntity> findByIsDeleted(Boolean aFalse, Sort sort);

    @Query("SELECT p FROM LocaleEntity p WHERE " +
            "(LOWER(p.localeId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.code) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.name) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.direction) LIKE CONCAT('%', LOWER(:query), '%')) AND p.isDeleted = false")
    Page<LocaleEntity> searchLocale(@Param("query") String query, PageRequest pageRequest);
    
    @Modifying
    @Transactional
    @Query(value = "UPDATE am_master_service.tbl_locales SET name = :name, direction = :direction, "
    		+ "locale_image = :localeImage, code = :code WHERE locale_id = :localeId", nativeQuery = true)
    int updateLocale(@Param("name") String name, 
                     @Param("direction") String direction, 
                     @Param("localeImage") String localeImage,
                     @Param("code") String code, 
    				 @Param("localeId") String localeId);
}
