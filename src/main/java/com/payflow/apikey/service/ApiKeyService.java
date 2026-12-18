package com.payflow.apikey.service;

import com.payflow.apikey.entity.ApiKey;

import java.util.List;

public interface ApiKeyService {


    ApiKey createApiKey(
            Long productId,
            String name,
            ApiKey.Environment environment
    );

    List<ApiKey> getApiKeysByProduct(Long productId);

    void revokeApiKey(Long apiKeyId);
}
