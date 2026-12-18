package com.payflow.payment.repository;

import com.payflow.payment.entity.Payment;
import com.payflow.payment.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByCompany_Id(Long companyId);

    Optional<Payment> findByIdAndCompany_Id(
            Long paymentId,
            Long companyId
    );

    List<Payment> findByInvoice_IdAndCompany_Id(
            Long invoiceId,
            Long companyId
    );

    @Query("""
        SELECT COALESCE(SUM(p.amount), 0)
        FROM Payment p
        WHERE p.invoice.id = :invoiceId
          AND p.company.id = :companyId
          AND p.status = :status
    """)
    BigDecimal sumAmountByInvoiceAndCompanyAndStatus(
            @Param("invoiceId") Long invoiceId,
            @Param("companyId") Long companyId,
            @Param("status") PaymentStatus status
    );
}