package com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.repository;

import com.qaplatform.aiscenario.infrastructure.adapter.out.persistence.entity.PaymentTransactionEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataPaymentTransactionRepository extends JpaRepository<PaymentTransactionEntity, UUID> {}
