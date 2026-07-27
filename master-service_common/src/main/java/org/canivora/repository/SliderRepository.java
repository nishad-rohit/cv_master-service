package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.SliderEntity;

import java.util.List;

@Repository
public interface SliderRepository extends JpaRepository<SliderEntity, String>, JpaSpecificationExecutor<SliderEntity> {
List<SliderEntity> findByLocale(String locale);

    @Query("SELECT p FROM SliderEntity p WHERE " +
            "(LOWER(p.sliderId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.title) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.channelId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.shortTitle) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.locale) LIKE CONCAT('%', LOWER(:query), '%'))"+
            "AND LOWER(p.locale) = LOWER(:locale)")
    Page<SliderEntity> searchSlider(@Param("query") String query, String locale, PageRequest pageRequest);

    Page<SliderEntity> findByLocale(String locale, PageRequest pageRequest);
    
    List<SliderEntity> findByLocaleAndTitle(String locale, String title);

}
