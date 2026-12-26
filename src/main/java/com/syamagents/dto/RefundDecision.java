package com.syamagents.dto;

public record RefundDecision(
    boolean eligible,
    String reason
) {}