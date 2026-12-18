package com.payflow.payment.service;

import com.payflow.auth.service.CurrentUserService;
import com.payflow.invoice.entity.Invoice;
import com.payflow.invoice.enums.InvoiceStatus;
import com.payflow.invoice.repository.InvoiceRepository;
import com.payflow.payment.dto.CreatePaymentRequest;
import com.payflow.payment.dto.PaymentResponse;
import com.payflow.payment.entity.Payment;
import com.payflow.payment.enums.PaymentStatus;
import com.payflow.payment.repository.PaymentRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.payflow.subscription.repository.SubscriptionRepository;
import com.payflow.subscription.entity.Subscription;
import com.payflow.subscription.enums.SubscriptionStatus;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final CurrentUserService currentUserService;

    private final SubscriptionRepository subscriptionRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            CurrentUserService currentUserService,
            SubscriptionRepository subscriptionRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.currentUserService = currentUserService;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Transactional
    public PaymentResponse createPayment(CreatePaymentRequest request) {

        Long companyId = currentUserService.getCurrentCompanyId();

        Invoice invoice = invoiceRepository
                .findByIdAndCompany_Id(request.invoiceId(), companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Invoice not found"
                ));

        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot record payment for a cancelled invoice"
            );
        }

        BigDecimal successfulAmount =
                paymentRepository.sumAmountByInvoiceAndCompanyAndStatus(
                        invoice.getId(),
                        companyId,
                        PaymentStatus.SUCCESS
                );

        BigDecimal outstandingAmount =
                invoice.getAmount().subtract(successfulAmount);

        if (request.amount().compareTo(outstandingAmount) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment exceeds the outstanding invoice amount"
            );
        }

        Payment payment = new Payment();
        payment.setCompany(invoice.getCompany());
        payment.setInvoice(invoice);
        payment.setAmount(request.amount());
        payment.setCurrency(invoice.getCurrency());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setTransactionReference(request.transactionReference());

        Payment savedPayment = paymentRepository.save(payment);

        return toResponse(savedPayment);
    }

    public List<PaymentResponse> getPayments() {

        Long companyId = currentUserService.getCurrentCompanyId();

        return paymentRepository.findByCompany_Id(companyId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public PaymentResponse getPayment(Long paymentId) {

        Long companyId = currentUserService.getCurrentCompanyId();

        Payment payment = paymentRepository
                .findByIdAndCompany_Id(paymentId, companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));

        return toResponse(payment);
    }

    @Transactional
    public PaymentResponse updatePaymentStatus(
            Long paymentId,
            PaymentStatus newStatus
    ) {

        Long companyId = currentUserService.getCurrentCompanyId();

        Payment payment = paymentRepository
                .findByIdAndCompany_Id(paymentId, companyId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Payment not found"
                ));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending payments can be updated"
            );
        }

        if (newStatus != PaymentStatus.SUCCESS
                && newStatus != PaymentStatus.FAILED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Allowed status updates are SUCCESS or FAILED"
            );
        }

        Invoice invoice = payment.getInvoice();

        if (newStatus == PaymentStatus.SUCCESS) {

            BigDecimal successfulAmount =
                    paymentRepository.sumAmountByInvoiceAndCompanyAndStatus(
                            invoice.getId(),
                            companyId,
                            PaymentStatus.SUCCESS
                    );

            BigDecimal totalAfterPayment =
                    successfulAmount.add(payment.getAmount());

            if (totalAfterPayment.compareTo(invoice.getAmount()) > 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Successful payments cannot exceed the invoice amount"
                );
            }

            if (totalAfterPayment.compareTo(invoice.getAmount()) == 0) {
                invoice.setStatus(InvoiceStatus.PAID);

                Subscription subscription = invoice.getSubscription();

                if (subscription != null
                        && subscription.getStatus() == SubscriptionStatus.PENDING) {
                    subscription.setStatus(SubscriptionStatus.ACTIVE);
                }
            }
        }

        payment.setStatus(newStatus);

        Payment savedPayment = paymentRepository.save(payment);

        return toResponse(savedPayment);
    }

    private PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getInvoice().getId(),
                payment.getInvoice().getInvoiceNumber(),
                payment.getCompany().getId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionReference(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}