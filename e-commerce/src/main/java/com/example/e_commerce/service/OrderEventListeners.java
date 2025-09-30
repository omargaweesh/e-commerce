package com.example.e_commerce.service;

import com.example.e_commerce.dto.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class OrderEventListeners {

    private final EmailServiceImpl emailService;
    private final AsyncLoggerImpl asyncLogger;



    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOrderCreated(OrderCreatedEvent event) {
        // send confirmation (mock)
        emailService.sendOrderConfirmation(event.getOrderId(), event.getCustomerId());

        // simulate async logging
        asyncLogger.logOrderCreated(event);
    }
}
