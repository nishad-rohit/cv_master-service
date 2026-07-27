package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.FaqEntity;

@Repository
public interface FaqRepository extends JpaRepository<FaqEntity, String> {
    @Query("SELECT DISTINCT faq FROM FaqEntity faq " +
            "LEFT JOIN faq.faqTranslation translation " +
            "WHERE " +
            "LOWER(faq.faqId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(CAST(faq.active AS string)) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(CAST(faq.position AS string)) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.question) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(translation.answer) LIKE CONCAT('%', LOWER(:query), '%')")
    Page<FaqEntity> searchFaq(@Param("query") String query, PageRequest pageRequest);

    Page<FaqEntity> findByFaqTranslationLocale(String locale, PageRequest of);


    Page<FaqEntity> findByActive(boolean b, PageRequest pageRequest);
}
