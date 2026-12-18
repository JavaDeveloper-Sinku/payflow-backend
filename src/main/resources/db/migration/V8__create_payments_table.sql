
CREATE TABLE payments (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          company_id BIGINT NOT NULL,
                          invoice_id BIGINT NOT NULL,

                          amount DECIMAL(12, 2) NOT NULL,
                          currency VARCHAR(3) NOT NULL DEFAULT 'INR',

                          payment_method VARCHAR(20) NOT NULL,
                          status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                          transaction_reference VARCHAR(100),

                          created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,

                          PRIMARY KEY (id),

                          CONSTRAINT fk_payments_company
                              FOREIGN KEY (company_id)
                                  REFERENCES companies(id),

                          CONSTRAINT fk_payments_invoice
                              FOREIGN KEY (invoice_id)
                                  REFERENCES invoices(id),

                          INDEX idx_payments_company_id (company_id),
                          INDEX idx_payments_invoice_id (invoice_id)
);
