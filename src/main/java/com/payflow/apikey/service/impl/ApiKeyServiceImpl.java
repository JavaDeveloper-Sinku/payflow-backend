
package com.payflow.apikey.service.impl;

import com.payflow.apikey.repository.ApiKeyRepository;
import com.payflow.apikey.service.ApiKeyService;
import com.payflow.apikey.entity.ApiKey;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ApiKeyServiceImpl implements ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;

    public ApiKeyServiceImpl(ApiKeyRepository apiKeyRepository) {
        this.apiKeyRepository = apiKeyRepository;
    }

    @Override
    public ApiKey createApiKey(
            Long productId,
            String name,
            ApiKey.Environment environment) {

        // API key generation logic will be implemented next.
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApiKey> getApiKeysByProduct(Long productId) {

        return apiKeyRepository.findByProductId(productId);
    }

    @Override
    public void revokeApiKey(Long apiKeyId) {

        // API key revocation logic will be implemented next.
    }
}
