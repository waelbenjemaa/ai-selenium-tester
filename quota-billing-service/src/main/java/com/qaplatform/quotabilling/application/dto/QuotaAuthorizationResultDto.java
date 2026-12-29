package com.qaplatform.quotabilling.application.dto;

import java.util.UUID;

public record QuotaAuthorizationResultDto(
        boolean authorized,
        UUID reservationId,
        long remainingMonthlyTokens,
        String reason) {}
