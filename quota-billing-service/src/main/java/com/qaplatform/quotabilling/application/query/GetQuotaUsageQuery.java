package com.qaplatform.quotabilling.application.query;

import java.util.UUID;

public record GetQuotaUsageQuery(String userId, UUID projectId) {}
