package com.example.e_commerce;


import com.example.e_commerce.dto.OrderResponse;
import com.example.e_commerce.entity.Order;
import com.example.e_commerce.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "id", target = "orderId")
    OrderResponse toDto(Order order);

    @Mapping(source = "product.id", target = "productId")
    OrderResponse.OrderItemDTO toItemDto(OrderItem orderItem);
}
