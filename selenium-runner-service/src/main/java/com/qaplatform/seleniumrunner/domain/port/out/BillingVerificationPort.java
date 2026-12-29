package com.qaplatform.seleniumrunner.domain.port.out;

import java.util.UUID;

public interface BillingVerificationPort {
    boolean isPaymentVerified(UUID paymentTransactionId);
}
