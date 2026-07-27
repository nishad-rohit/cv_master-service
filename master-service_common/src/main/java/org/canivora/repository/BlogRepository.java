package org.canivora.repository;

import java.util.List;
import org.canivora.entity.BlogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BlogRepository extends JpaRepository<BlogEntity, String> {

    BlogEntity findByBlogIdAndIsDeletedAndBlogTranslationLocale(String blogId, boolean isDeleted, String locale);



    @Query("SELECT DISTINCT p FROM BlogEntity p " +
            "LEFT JOIN p.blogTranslation t " +
            "LEFT JOIN p.blogCategory pc " +
            "WHERE p.isDeleted = false AND (" +
            "LOWER(p.blogId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.slug) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(CAST(p.isFeatured AS string)) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(CAST(p.status AS string)) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(t.author) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(t.metaTitle) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(t.title) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(pc.blogCategoryId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(t.locale) LIKE CONCAT('%', LOWER(:query), '%')" +
            ")")
    Page<BlogEntity> searchBlog(@Param("query") String blogQuery, Pageable pageable);

    List<BlogEntity> findTop2ByIsDeletedAndIsFeatured(Boolean isDeleted, Boolean isFeatured);
}
