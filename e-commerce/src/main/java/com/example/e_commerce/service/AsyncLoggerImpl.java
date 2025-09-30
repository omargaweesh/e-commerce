package com.example.e_commerce.service;

import com.example.e_commerce.dto.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AsyncLoggerImpl {


    public void logOrderCreated(OrderCreatedEvent event) {
        log.debug("Mock Logging {}" , event);
    }
}
