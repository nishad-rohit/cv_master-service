package org.canivora.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.ChannelEntity;

import java.util.Optional;

@Repository
public interface ChannelRepository extends JpaRepository<ChannelEntity, String>, JpaSpecificationExecutor<ChannelEntity> {
    Optional<ChannelEntity> findByCodeIgnoreCase(String code);

    @Query("SELECT p FROM ChannelEntity p WHERE " +
            "(LOWER(p.channelId) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.code) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.description) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(p.status) LIKE CONCAT('%', LOWER(:query), '%'))")
    Page<ChannelEntity> searchChannel(@Param("query") String query, PageRequest pageRequest);
}
