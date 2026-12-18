CREATE TABLE api_keys (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          product_id BIGINT NOT NULL,

                          name VARCHAR(100) NOT NULL,
                          key_hash VARCHAR(255) NOT NULL,
                          key_prefix VARCHAR(12) NOT NULL,

                          environment VARCHAR(20) NOT NULL,
                          status VARCHAR(20) NOT NULL,

                          created_at DATETIME NOT NULL,
                          last_used_at DATETIME NULL,
                          revoked_at DATETIME NULL,

                          PRIMARY KEY (id),

                          CONSTRAINT uk_api_keys_key_hash
                              UNIQUE (key_hash),

                          CONSTRAINT fk_api_keys_product
                              FOREIGN KEY (product_id)
                                  REFERENCES products(id)
);
