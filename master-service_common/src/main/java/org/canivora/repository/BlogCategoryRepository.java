package org.canivora.repository;

import org.canivora.entity.BlogCategoryEntity;
import org.canivora.entity.BlogEntity;
import org.canivora.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BlogCategoryRepository extends JpaRepository<BlogCategoryEntity, String>,
        JpaSpecificationExecutor<BlogCategoryEntity> {

    BlogCategoryEntity findByTitle(String title);
    BlogCategoryEntity findByBlogCategoryIdAndIsDeleted(String title, boolean isDeleted);


    @Query("SELECT DISTINCT  p FROM BlogCategoryEntity p " +
             "WHERE " +
            "LOWER(p.blogCategoryId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.status) LIKE CONCAT('%', LOWER(:query), '%') " +
            " AND p.isDeleted = false")
    Page<BlogCategoryEntity> searchBlog(@Param("query") String blogQuery, PageRequest pageable);

    List<BlogCategoryEntity> findByIsDeletedAndStatus(Boolean isDeleted, Status status);
}
