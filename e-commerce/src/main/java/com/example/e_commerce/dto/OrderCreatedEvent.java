package com.example.e_commerce.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class OrderCreatedEvent {
    private  Long orderId;
    private  Long customerId;
    private  Double totalAmount;

}