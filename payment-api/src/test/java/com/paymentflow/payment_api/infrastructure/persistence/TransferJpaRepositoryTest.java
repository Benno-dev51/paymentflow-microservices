package com.paymentflow.payment_api.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
class TransferJpaRepositoryTest {

    @Autowired
    private TransferJpaRepository transferJpaRepository;

    @Test
    void rejectsDuplicateIdempotencyKeyAtDatabaseConstraint() {
        transferJpaRepository.saveAndFlush(transfer("transfer-1", "same-key"));

        assertThrows(DataIntegrityViolationException.class,
                () -> transferJpaRepository.saveAndFlush(transfer("transfer-2", "same-key")));
    }

    private static TransferEntity transfer(String transferId, String idempotencyKey) {
        return new TransferEntity(
                transferId,
                idempotencyKey,
                "1234567890",
                "0987654321",
                new BigDecimal("25.50"),
                "Test transfer",
                "PENDING",
                LocalDateTime.now()
        );
    }
}
