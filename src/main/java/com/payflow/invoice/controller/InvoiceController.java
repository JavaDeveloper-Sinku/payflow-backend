
package com.payflow.invoice.controller;

import com.payflow.invoice.dto.CreateInvoiceRequest;
import com.payflow.invoice.dto.InvoiceResponse;
import com.payflow.invoice.dto.UpdateInvoiceStatusRequest;
import com.payflow.invoice.service.InvoiceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse createInvoice(
            @Valid @RequestBody CreateInvoiceRequest request
    ) {
        return invoiceService.createInvoice(request);
    }

    @GetMapping
    public List<InvoiceResponse> getInvoices() {
        return invoiceService.getInvoices();
    }

    @GetMapping("/{invoiceId}")
    public InvoiceResponse getInvoice(
            @PathVariable Long invoiceId
    ) {
        return invoiceService.getInvoice(invoiceId);
    }

    @PatchMapping("/{invoiceId}/status")
    public InvoiceResponse updateStatus(
            @PathVariable Long invoiceId,
            @Valid @RequestBody UpdateInvoiceStatusRequest request
    ) {
        return invoiceService.updateStatus(invoiceId, request);
    }

    @DeleteMapping("/{invoiceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInvoice(
            @PathVariable Long invoiceId
    ) {
        invoiceService.deleteInvoice(invoiceId);
    }
}
