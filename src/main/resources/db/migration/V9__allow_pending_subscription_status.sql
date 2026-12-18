ALTER TABLE subscriptions
DROP CHECK chk_subscription_status;

ALTER TABLE subscriptions
    ADD CONSTRAINT chk_subscription_status
        CHECK (status IN ('PENDING', 'ACTIVE', 'CANCELLED', 'EXPIRED'));