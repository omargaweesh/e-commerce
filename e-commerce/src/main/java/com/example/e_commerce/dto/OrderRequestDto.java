package com.example.e_commerce.dto;


import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequestDto {
    private Long customerId;
    private List<OrderItemRequestDto> items;
}
