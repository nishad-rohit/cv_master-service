package org.canivora.repository;

import java.util.List;
import org.canivora.entity.PaymentConfigEntity;
import org.canivora.enums.PaymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentConfigRepository extends JpaRepository<PaymentConfigEntity, String> {

    List<PaymentConfigEntity> findByPaymentTypeAndStatus(PaymentType paymentType, Boolean status);

}
