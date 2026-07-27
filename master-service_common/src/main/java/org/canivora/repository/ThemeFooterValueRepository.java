package org.canivora.repository;

import javax.transaction.Transactional;

import org.canivora.entity.ThemeKeyValueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ThemeFooterValueRepository extends JpaRepository<ThemeKeyValueEntity, String>{

	
	@Transactional
	@Modifying
	@Query(value = "DELETE FROM cv_master_service.tbl_theme_footer_value f \r\n"
			+ "WHERE f.footer_value_id= :key AND f.footer_id= :footerId", nativeQuery = true)
	void deleteByFooterValueIdAndFooterId(String key, String footerId);
	
	@Transactional
	@Modifying
	@Query(value = "DELETE FROM cv_master_service.tbl_theme_footer_value f \r\n"
			+ "WHERE f.footer_id= :footerId", nativeQuery = true)
	void deleteByFooterId(String footerId);
	
	ThemeKeyValueEntity findByThemeFooterFooterIdAndKey(String footerId, String key);
}
