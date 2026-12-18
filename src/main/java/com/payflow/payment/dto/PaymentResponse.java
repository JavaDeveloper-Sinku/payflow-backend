package com.payflow.payment.dto;

import com.payflow.payment.enums.PaymentMethod;
import com.payflow.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long paymentId,
        Long invoiceId,
        String invoiceNumber,
        Long companyId,
        BigDecimal amount,
        String currency,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        String transactionReference,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}