package com.qaplatform.seleniumrunner.application.dto;

public record ExportedReportDto(
        byte[] content,
        String contentType,
        String fileName) {}
