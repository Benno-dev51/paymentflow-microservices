package com.paymentflow.payment_api.application.port;

import com.paymentflow.payment_api.model.Transfer;

import java.util.Optional;

public interface TransferStore {

    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);

    Transfer saveAndFlush(Transfer transfer);
}
