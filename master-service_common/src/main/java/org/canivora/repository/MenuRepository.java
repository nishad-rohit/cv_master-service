package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.MenuEntity;
import org.canivora.enums.Status;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuRepository extends JpaRepository<MenuEntity, String> , JpaSpecificationExecutor<MenuEntity> {
	Page<MenuEntity> findByMenuTranslationLocale(String locale, PageRequest pageRequest);
    Optional<MenuEntity> findByMenuIdAndMenuTranslationLocale(String menuId, String locale);
    @Query("SELECT DISTINCT menu FROM MenuEntity menu " +
            "LEFT JOIN menu.menuTranslation translation " +
            "WHERE " +
            "LOWER(menu.menuId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(menu.menuUrl) LIKE CONCAT('%', LOWER(:query), '%') ESCAPE '\\' OR " +
            "LOWER(menu.iconPath) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(menu.parentId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "(CAST(menu.position AS string) LIKE CONCAT('%', :query, '%')) OR " +  // Handle integer as string for partial matching
            "LOWER(menu.status) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.locale) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.title) LIKE CONCAT('%', LOWER(:query), '%')")
    Page<MenuEntity> searchMenu(@Param("query") String query, PageRequest pageRequest);
    List<MenuEntity> findByParentIdAndMenuTranslationTitle(String parentId, String title);
    List<MenuEntity> findByParentIdAndMenuUrl(String parentId, String url);
    List<MenuEntity> findByStatus(Status status);

}
