package com.paymentflow.payment_api.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransferJpaRepository extends JpaRepository<TransferEntity, String> {

    Optional<TransferEntity> findByIdempotencyKey(String idempotencyKey);
}
