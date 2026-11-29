package com.paymentflow.payment_api.service;

import com.paymentflow.payment_api.application.TransferPersistenceWriter;
import com.paymentflow.payment_api.application.port.TransferStore;
import com.paymentflow.payment_api.dto.TransferRequest;
import com.paymentflow.payment_api.model.Transfer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferProducerTest {

    @Mock
    private TransferStore transferStore;

    @Mock
    private TransferPersistenceWriter persistenceWriter;

    @Mock
    private KafkaTemplate<String, Transfer> kafkaTemplate;

    @InjectMocks
    private TransferProducer transferProducer;

    @Test
    void repeatedIdempotencyKeyReturnsOriginalTransferAndPublishesOnce() {
        String idempotencyKey = "request-123";
        Transfer originalTransfer = existingTransfer(idempotencyKey);
        when(transferStore.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.empty(), Optional.of(originalTransfer));
        when(persistenceWriter.saveAndFlush(any(Transfer.class)))
                .thenReturn(originalTransfer);

        Transfer firstResponse = transferProducer.sendTransferEvent(validRequest(), idempotencyKey);
        Transfer repeatedResponse = transferProducer.sendTransferEvent(validRequest(), idempotencyKey);

        assertEquals(firstResponse.getId(), repeatedResponse.getId());
        assertSame(originalTransfer, repeatedResponse);
        verify(persistenceWriter, times(1)).saveAndFlush(any(Transfer.class));
        verify(kafkaTemplate, times(1))
                .send(eq("payment-events"), eq(firstResponse.getId().toString()), any(Transfer.class));
    }

    @Test
    void concurrentDuplicateReturnsPersistedTransferWithoutPublishingAgain() {
        String idempotencyKey = "request-race";
        Transfer originalTransfer = existingTransfer(idempotencyKey);
        when(transferStore.findByIdempotencyKey(idempotencyKey))
                .thenReturn(Optional.empty(), Optional.of(originalTransfer));
        when(persistenceWriter.saveAndFlush(any(Transfer.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate idempotency key"));

        Transfer response = transferProducer.sendTransferEvent(validRequest(), idempotencyKey);

        assertSame(originalTransfer, response);
        verify(kafkaTemplate, never()).send(any(String.class), any(String.class), any(Transfer.class));
    }

    private static TransferRequest validRequest() {
        return new TransferRequest(
                "1234567890",
                "0987654321",
                new BigDecimal("25.50"),
                "Test transfer"
        );
    }

    private static Transfer existingTransfer(String idempotencyKey) {
        return Transfer.builder()
                .id(UUID.randomUUID())
                .idempotencyKey(idempotencyKey)
                .sourceAccount("1234567890")
                .destinationAccount("0987654321")
                .amount(new BigDecimal("25.50"))
                .status("PENDING")
                .build();
    }
}
