package org.canivora.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.canivora.entity.CoreConfigEntity;

import java.util.List;

@Repository
public interface CoreConfigRepository extends JpaRepository<CoreConfigEntity, String>, JpaSpecificationExecutor<CoreConfigEntity> {

    @Query("SELECT c FROM CoreConfigEntity c WHERE c.code LIKE %:code% ")
    List<CoreConfigEntity> findByCode(@Param("code") String code);
    CoreConfigEntity findByCoreConfigId(String code);
    CoreConfigEntity findByCoreConfigIdAndLocaleCode(String code, String locale);

}
