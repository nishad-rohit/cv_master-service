package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.canivora.entity.CmsPagesEntity;

@Repository
public interface CmsPagesRepository extends JpaRepository<CmsPagesEntity, String>, JpaSpecificationExecutor<CmsPagesEntity> {

    Page<CmsPagesEntity> findByCmsPageTranslationLocale(String locale, PageRequest of);

    CmsPagesEntity findByCmsPageTranslationPageTitle(String pagTitle);

}
