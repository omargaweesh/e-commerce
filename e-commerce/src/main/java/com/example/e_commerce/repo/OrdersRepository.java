package com.example.e_commerce.repo;

import com.example.e_commerce.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface OrdersRepository extends JpaRepository<Order,Long> {

    Page<Order> findAll(Pageable page);

    @Query("select o from Order o JOIN FETCH o.items i JOIN FETCH i.product where o.totalAmount > 1000")
    List<Order> getBiggestOrders();
}

