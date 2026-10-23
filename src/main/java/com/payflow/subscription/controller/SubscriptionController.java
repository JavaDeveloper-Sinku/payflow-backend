
package com.payflow.subscription.controller;

import com.payflow.subscription.dto.CreateSubscriptionRequest;
import com.payflow.subscription.dto.SubscriptionResponse;
import com.payflow.subscription.dto.UpdateSubscriptionRequest;
import com.payflow.subscription.service.SubscriptionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request
    ) {
        return subscriptionService.createSubscription(request);
    }

    @GetMapping
    public List<SubscriptionResponse> getSubscriptions() {
        return subscriptionService.getSubscriptions();
    }

    @GetMapping("/{subscriptionId}")
    public SubscriptionResponse getSubscription(
            @PathVariable Long subscriptionId
    ) {
        return subscriptionService.getSubscription(subscriptionId);
    }

    @PatchMapping("/{subscriptionId}/status")
    public SubscriptionResponse updateStatus(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody UpdateSubscriptionRequest request
    ) {
        return subscriptionService.updateStatus(subscriptionId, request);
    }

    @DeleteMapping("/{subscriptionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSubscription(
            @PathVariable Long subscriptionId
    ) {
        subscriptionService.deleteSubscription(subscriptionId);
    }
}
