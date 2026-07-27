package org.canivora.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.canivora.entity.StateEntity;
@Repository
public interface StateRepository extends JpaRepository<StateEntity, String>, JpaSpecificationExecutor<StateEntity> {
	
}
