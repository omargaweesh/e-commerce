package com.example.e_commerce.controller;


import com.example.e_commerce.OrderMapper;
import com.example.e_commerce.dto.OrderRequestDto;
import com.example.e_commerce.dto.OrderResponse;
import com.example.e_commerce.entity.Order;
import com.example.e_commerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;


    @GetMapping
    public Page<Order> getOrders(@RequestParam(name = "page",defaultValue = "0") int page
                                ,@RequestParam(name="size",defaultValue = "5") int size) {

        return orderService.getOrders(page,size);
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequestDto request) {
        Order saved = orderService.createOrder(request);
        return ResponseEntity.ok(orderMapper.toDto(saved));
    }

    @GetMapping("/largeOrders")
    public ResponseEntity<List<Order>> getBiggestOrders() {

        return ResponseEntity.ok(orderService.getBiggestOrders());
    }
}
