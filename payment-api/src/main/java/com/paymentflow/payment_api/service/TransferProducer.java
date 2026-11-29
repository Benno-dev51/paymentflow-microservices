package com.paymentflow.payment_api.service;

import com.paymentflow.payment_api.application.TransferPersistenceWriter;
import com.paymentflow.payment_api.application.port.TransferStore;
import com.paymentflow.payment_api.dto.TransferRequest;
import com.paymentflow.payment_api.model.Transfer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferProducer {

    private final TransferStore transferStore;
    private final TransferPersistenceWriter persistenceWriter;
    private final KafkaTemplate<String, Transfer> kafkaTemplate;
    private static final String TOPIC = "payment-events";

    public Transfer sendTransferEvent(TransferRequest request, String idempotencyKey) {
        var existingTransfer = transferStore.findByIdempotencyKey(idempotencyKey);
        if (existingTransfer.isPresent()) {
            return existingTransfer.get();
        }

        Transfer transferEvent = Transfer.builder()
                .id(UUID.randomUUID())
                .idempotencyKey(idempotencyKey)
                .sourceAccount(request.sourceAccount())
                .destinationAccount(request.destinationAccount())
                .amount(request.amount())
                .concept(request.concept())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .build();

        Transfer persistedTransfer;
        try {
            persistedTransfer = persistenceWriter.saveAndFlush(transferEvent);
        } catch (DataIntegrityViolationException exception) {
            return transferStore.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> exception);
        }

        log.info("Publicando transferencia {} con Idempotency-Key {} al topic {}",
                persistedTransfer.getId(), idempotencyKey, TOPIC);

        kafkaTemplate.send(TOPIC, persistedTransfer.getId().toString(), persistedTransfer);
        return persistedTransfer;
    }
}