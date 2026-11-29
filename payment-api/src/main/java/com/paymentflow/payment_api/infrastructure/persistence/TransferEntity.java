package com.paymentflow.payment_api.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "transfers",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_transfers_idempotency_key",
                columnNames = "idempotency_key"
        )
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransferEntity {

    @Id
    @Column(name = "transfer_id", nullable = false, length = 36)
    private String transferId;

    @Column(name = "idempotency_key", nullable = false, length = 128)
    private String idempotencyKey;

    @Column(name = "source_account", nullable = false, length = 18)
    private String sourceAccount;

    @Column(name = "destination_account", nullable = false, length = 18)
    private String destinationAccount;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal amount;

    @Column(length = 100)
    private String concept;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public TransferEntity(
            String transferId,
            String idempotencyKey,
            String sourceAccount,
            String destinationAccount,
            BigDecimal amount,
            String concept,
            String status,
            LocalDateTime timestamp) {
        this.transferId = transferId;
        this.idempotencyKey = idempotencyKey;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.concept = concept;
        this.status = status;
        this.timestamp = timestamp;
    }
}
