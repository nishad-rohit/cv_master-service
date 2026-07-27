package org.canivora.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.canivora.entity.ThemeEntity;
import org.canivora.entity.ThemeFooterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ThemeFooterRepository extends JpaRepository<ThemeFooterEntity, String>{
	
	@Transactional
	@Modifying
	@Query(value = "DELETE FROM am_master_service.tbl_theme_footer f \r\n"
			+ "WHERE f.footer_id= :footerId AND f.theme_id= :themeId", nativeQuery = true)
	void deleteByFooterId(String footerId, ThemeEntity themeId);
	
	@Transactional
	@Modifying
	@Query(value = "DELETE FROM cv_master_service.tbl_theme_footer f \r\n"
			+ "WHERE f.locale= :locale AND f.theme_id= :themeId", nativeQuery = true)
	void deleteByLocaleAndThemeId(String locale, String themeId);
	
	@Transactional
	@Modifying
	@Query(value = "DELETE FROM cv_master_service.tbl_theme_footer f \r\n"
			+ "WHERE f.locale= :locale AND f.theme_id= :themeId AND f.footer_id= :footerId", nativeQuery = true)
	void deleteByLocaleAndThemeIdAndFooterId(String locale, String themeId, String footerId);
	
	List<ThemeFooterEntity>  findByThemeThemeIdAndLocale(String themeId, String locale);
	
	ThemeFooterEntity findByTitleAndThemeThemeId(String title, String themeId);
}
