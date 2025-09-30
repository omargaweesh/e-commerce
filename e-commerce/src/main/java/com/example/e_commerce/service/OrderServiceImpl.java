package com.example.e_commerce.service;


import com.example.e_commerce.OrderMapper;
import com.example.e_commerce.dto.OrderCreatedEvent;
import com.example.e_commerce.dto.OrderRequestDto;
import com.example.e_commerce.entity.Order;
import com.example.e_commerce.entity.OrderItem;
import com.example.e_commerce.entity.Payment;
import com.example.e_commerce.entity.Product;
import com.example.e_commerce.exception.InsufficientStockException;
import com.example.e_commerce.repo.OrdersRepository;
import com.example.e_commerce.repo.PaymentRepository;
import com.example.e_commerce.repo.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService{

    private final OrdersRepository ordersRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher publisher;
    private final PaymentRepository paymentRepository;

    @Override
    public Page<Order> getOrders(int page,int size) {
        PageRequest pageable= PageRequest.of(page,size);
        Page<Order> orders= ordersRepository.findAll(pageable);
        return orders;
    }


    @Transactional
    public Order createOrder(OrderRequestDto request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }

        // Build empty order
        Order order = Order.builder()
                .customerId(request.getCustomerId())
                .build();

        double total = 0.0;

        // Process each item
        for (var itemReq : request.getItems()) {
            Product product = productRepository.findByIdForUpdate(itemReq.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + itemReq.getProductId()));

            if (product.getStockQuantity() < itemReq.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product id " + product.getId());
            }

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());

            // Calculate price
            double itemPrice = product.getPrice() * itemReq.getQuantity();
            total += itemPrice;

            // Build order item
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .price(product.getPrice())
                    .build();

            order.addItem(orderItem);
        }

        order.setTotalAmount(total);
        Order orderRes = ordersRepository.save(order);
        Payment payment = Payment.builder().order(orderRes)
                .amount(orderRes.getTotalAmount())
                .status(1).build();
        paymentRepository.save(payment);

        publisher.publishEvent(new OrderCreatedEvent(order.getId(), order.getCustomerId(), order.getTotalAmount()));

        return orderRes;
    }

    @Override
    public List<Order> getBiggestOrders() {
        List<Order> orders=ordersRepository.getBiggestOrders();
        return orders;
    }
}



