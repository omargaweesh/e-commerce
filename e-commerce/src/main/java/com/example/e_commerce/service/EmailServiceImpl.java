package com.example.e_commerce.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailServiceImpl {


    public void sendOrderConfirmation(Long orderId, Long customerId) {
      log.info("Mock Sending Confirmation Email With {} And Customer {}",orderId ,customerId);
    }
}
