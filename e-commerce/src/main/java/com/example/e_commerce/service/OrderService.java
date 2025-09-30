package com.example.e_commerce.service;

import com.example.e_commerce.dto.OrderRequestDto;
import com.example.e_commerce.entity.Order;
import org.springframework.data.domain.Page;

import java.util.List;

public interface OrderService {


    Page<Order> getOrders(int page, int size);

    Order createOrder(OrderRequestDto request);

    List<Order> getBiggestOrders();
}
