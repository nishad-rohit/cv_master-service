package org.canivora.repository;

import org.canivora.entity.ThemeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ThemeRepository extends JpaRepository<ThemeEntity, String>, JpaSpecificationExecutor<ThemeEntity> {
	
	@Query("SELECT t FROM ThemeEntity t WHERE " +
	        "(LOWER(t.themeId) LIKE CONCAT('%', LOWER(:exactSearchParam), '%') OR " +
	        "LOWER(t.channelId) LIKE CONCAT('%', LOWER(:exactSearchParam), '%') OR " +
	        "LOWER(t.type) LIKE CONCAT('%', LOWER(:exactSearchParam), '%') OR " +
	        "LOWER(t.name) LIKE CONCAT('%', LOWER(:exactSearchParam), '%') OR " +
	        "CAST(t.sortOrder AS string) LIKE CONCAT('%', :exactSearchParam, '%') OR " +
	        "LOWER(t.status) LIKE CONCAT('%', LOWER(:exactSearchParam), '%'))")
	Page<ThemeEntity> searchThemeByExactMatch(@Param("exactSearchParam") String exactSearchParam, 
	                                          PageRequest pageRequest);

	
	ThemeEntity findByThemeId(String id);
	
	Page<ThemeEntity> findByThemeFooterLocale(String locale, 
            PageRequest pageRequest);
	
	ThemeEntity findByThemeIdAndThemeFooterLocale(String themeId, String locale);
}
