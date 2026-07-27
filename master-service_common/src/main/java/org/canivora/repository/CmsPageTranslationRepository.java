package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.CmsPageTranslationEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface CmsPageTranslationRepository extends JpaRepository<CmsPageTranslationEntity, String>,
        JpaSpecificationExecutor<CmsPageTranslationEntity> {
    Optional<CmsPageTranslationEntity> findByPageTitle(String pageTitle);
    Optional<CmsPageTranslationEntity> findByUrlKey(String pageTitle);

    Page<CmsPageTranslationEntity> findByLocale(String locale, Pageable pageable);
    List<CmsPageTranslationEntity> findByLocale(Sort sort, String locale);

    @Query("SELECT DISTINCT translation FROM CmsPageTranslationEntity translation " +
            "LEFT JOIN translation.cmsPages cms " +
            "WHERE " +
            "(LOWER(translation.cmsTranslationId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.channelId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.pageTitle) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(cms.cmsPageId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.urlKey) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.metaTitle) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.metaDescription) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.metaKeywords) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.locale) LIKE CONCAT('%', LOWER(:query), '%')) AND " +
            "translation.locale = :locale")
    Page<CmsPageTranslationEntity> searchCmsPageTranslations(@Param("query") String query,
                                                             @Param("locale") String locale, PageRequest pageRequest);

}
