package com.example.e_commerce.service;

import com.example.e_commerce.dto.OrderItemRequestDto;
import com.example.e_commerce.dto.OrderRequestDto;
import com.example.e_commerce.entity.Order;
import com.example.e_commerce.entity.Payment;
import com.example.e_commerce.entity.Product;
import com.example.e_commerce.repo.OrdersRepository;
import com.example.e_commerce.repo.PaymentRepository;
import com.example.e_commerce.repo.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest
public class OrderServiceIntegrationTest {
    @Autowired
    private OrderServiceImpl orderService;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private OrdersRepository ordersRepository;
    @Autowired
    private PaymentRepository paymentRepository;


    @Test
    @Transactional
    @Rollback
    void createOrder_persistsOrderAndPayment_andDeductsStock() {
        Product product = Product.builder()
                .name("Laptop")
                .price(1000.0)
                .stockQuantity(10)
                .build();
        product = productRepository.save(product);

        OrderItemRequestDto itemDto = new OrderItemRequestDto(product.getId(), 2);
        OrderRequestDto request = new OrderRequestDto(123L, List.of(itemDto));

        Order order = orderService.createOrder(request);

        assertThat(order.getId()).isNotNull();
        assertThat(order.getTotalAmount()).isEqualTo(2000.0);

        Order dbOrder = ordersRepository.findById(order.getId()).orElseThrow();
        assertThat(dbOrder.getItems()).hasSize(1);

        Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();
        assertThat(updatedProduct.getStockQuantity()).isEqualTo(8);

        List<Payment> payments = paymentRepository.findAll();
        assertThat(payments).hasSize(4);
        assertThat(payments.get(3).getAmount()).isEqualTo(2000.0);
    }


}






