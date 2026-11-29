package com.paymentflow.payment_api.infrastructure.persistence;

import com.paymentflow.payment_api.application.port.TransferStore;
import com.paymentflow.payment_api.model.Transfer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TransferPersistenceAdapter implements TransferStore {

    private final TransferJpaRepository transferJpaRepository;

    @Override
    public Optional<Transfer> findByIdempotencyKey(String idempotencyKey) {
        return transferJpaRepository.findByIdempotencyKey(idempotencyKey)
                .map(TransferPersistenceAdapter::toTransfer);
    }

    @Override
    public Transfer saveAndFlush(Transfer transfer) {
        TransferEntity savedEntity = transferJpaRepository.saveAndFlush(toEntity(transfer));
        return toTransfer(savedEntity);
    }

    private static TransferEntity toEntity(Transfer transfer) {
        return new TransferEntity(
                transfer.getId().toString(),
                transfer.getIdempotencyKey(),
                transfer.getSourceAccount(),
                transfer.getDestinationAccount(),
                transfer.getAmount(),
                transfer.getConcept(),
                transfer.getStatus(),
                transfer.getCreatedAt()
        );
    }

    private static Transfer toTransfer(TransferEntity entity) {
        return Transfer.builder()
                .id(UUID.fromString(entity.getTransferId()))
                .idempotencyKey(entity.getIdempotencyKey())
                .sourceAccount(entity.getSourceAccount())
                .destinationAccount(entity.getDestinationAccount())
                .amount(entity.getAmount())
                .concept(entity.getConcept())
                .status(entity.getStatus())
                .createdAt(entity.getTimestamp())
                .build();
    }
}
