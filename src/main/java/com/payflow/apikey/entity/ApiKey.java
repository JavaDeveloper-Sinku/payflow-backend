package com.payflow.apikey.entity;


import com.payflow.product.entity.Product;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Entity
@Data
@Getter
@Setter

@Table(name = "api_keys")
public class ApiKey {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "product_id", nullable = false)
        private Product product;

        @Column(nullable = false, length = 100)
        private String name;

        @Column(nullable = false, unique = true)
        private String keyHash;

        @Column(nullable = false, length = 12)
        private String keyPrefix;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private Environment environment;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false, length = 20)
        private Status status;

        private LocalDateTime createdAt;

        private LocalDateTime lastUsedAt;

        private LocalDateTime revokedAt;

        @PrePersist
        public void onCreate() {
            this.createdAt = LocalDateTime.now();
            this.status = Status.ACTIVE;
        }

        public enum Environment {
            TEST,
            LIVE
        }

        public enum Status {
            ACTIVE,
            REVOKED
        }

    }





