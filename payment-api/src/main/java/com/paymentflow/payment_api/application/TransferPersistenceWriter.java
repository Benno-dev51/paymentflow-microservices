package com.paymentflow.payment_api.application;

import com.paymentflow.payment_api.application.port.TransferStore;
import com.paymentflow.payment_api.model.Transfer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferPersistenceWriter {

    private final TransferStore transferStore;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Transfer saveAndFlush(Transfer transfer) {
        return transferStore.saveAndFlush(transfer);
    }
}
