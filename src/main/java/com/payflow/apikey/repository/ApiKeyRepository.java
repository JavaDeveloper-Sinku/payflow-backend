package com.payflow.apikey.repository;

import com.payflow.apikey.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {


    List<ApiKey> findByProductId(Long productId);

    Optional<ApiKey> findByKeyHash(String keyHash);

    List<ApiKey> findByProductIdAndStatus(
            Long productId,
            ApiKey.Status status
    );
}
