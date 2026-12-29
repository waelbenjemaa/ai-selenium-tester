package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.PaymentTransaction;
import java.util.Optional;
import java.util.UUID;

public interface PaymentTransactionRepositoryPort {
    PaymentTransaction save(PaymentTransaction transaction);
    Optional<PaymentTransaction> findById(UUID id);
}
