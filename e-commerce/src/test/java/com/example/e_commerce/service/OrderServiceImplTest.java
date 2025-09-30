package com.example.e_commerce.service;

import com.example.e_commerce.dto.OrderCreatedEvent;
import com.example.e_commerce.dto.OrderItemRequestDto;
import com.example.e_commerce.dto.OrderRequestDto;
import com.example.e_commerce.entity.Order;
import com.example.e_commerce.entity.Payment;
import com.example.e_commerce.entity.Product;
import com.example.e_commerce.repo.OrdersRepository;
import com.example.e_commerce.repo.PaymentRepository;
import com.example.e_commerce.repo.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import com.example.e_commerce.exception.InsufficientStockException;

import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {
    @Mock
    private OrdersRepository ordersRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private ApplicationEventPublisher publisher;
    @InjectMocks
    private OrderServiceImpl orderService;


    @Test
    void createOrder_savesOrder_andPublishesEvent() {

        Long customerId = 1L;
        Long productId = 10L;


        Product product = Product.builder()
                .id(productId)
                .name("Laptop")
                .price(500.0)
                .stockQuantity(5)
                .build();

        OrderItemRequestDto itemDto = new OrderItemRequestDto(productId, 2);
        OrderRequestDto request = new OrderRequestDto(customerId, List.of(itemDto));

        when(productRepository.findByIdForUpdate(productId)).thenReturn(Optional.of(product));


        Order savedOrder = Order.builder()
                .id(99L)
                .customerId(customerId)
                .totalAmount(1000.0)
                .build();

        when(ordersRepository.save(any(Order.class))).thenReturn(savedOrder);


        Order result = orderService.createOrder(request);


        assertThat(result.getId()).isEqualTo(99L);
        assertThat(result.getTotalAmount()).isEqualTo(1000.0);


        assertThat(product.getStockQuantity()).isEqualTo(3); // 5 - 2


        verify(ordersRepository).save(any(Order.class));
        verify(paymentRepository).save(any(Payment.class));

        ArgumentCaptor<OrderCreatedEvent> captor = ArgumentCaptor.forClass(OrderCreatedEvent.class);
        verify(publisher).publishEvent(captor.capture());

        OrderCreatedEvent event = captor.getValue();
        assertThat(event.getCustomerId()).isEqualTo(customerId);
        assertThat(event.getTotalAmount()).isEqualTo(1000.0);
    }

    @Test
    void createOrder_shouldRollback_whenExceptionOccursAfterOrderSave() {
        // Arrange
        Long productId = 1L;
        Product product = Product.builder()
                .id(productId)
                .name("TV")
                .price(300.0)
                .stockQuantity(10)
                .build();

        OrderItemRequestDto itemDto = new OrderItemRequestDto(productId, 2);
        OrderRequestDto request = new OrderRequestDto(100L, List.of(itemDto));

        when(productRepository.findByIdForUpdate(productId))
                .thenReturn(Optional.of(product));

        Order savedOrder = Order.builder()
                .id(50L)
                .customerId(100L)
                .totalAmount(600.0)
                .build();
        when(ordersRepository.save(any(Order.class))).thenReturn(savedOrder);

        when(paymentRepository.save(any())).thenThrow(new RuntimeException("DB error"));

        // Act + Assert
        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("DB error");

        verify(ordersRepository).save(any(Order.class));

        verify(paymentRepository).save(any());

        verify(publisher, never()).publishEvent(any());
    }

    @Test
    void createOrder_throwsException_whenNoItems() {
        // Arrange
        OrderRequestDto request = new OrderRequestDto(1L, List.of());

        // Act + Assert
        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Order must contain at least one item.");
    }

    @Test
    void createOrder_throwsException_whenStockInsufficient() {
        // Arrange
        Long productId = 2L;

        Product product = Product.builder()
                .id(productId)
                .name("Phone")
                .price(100.0)
                .stockQuantity(1) // too low
                .build();

        OrderItemRequestDto itemDto = new OrderItemRequestDto(productId, 3);
        OrderRequestDto request = new OrderRequestDto(2L, List.of(itemDto));

        when(productRepository.findByIdForUpdate(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Insufficient stock for product id " + productId);
    }
}




