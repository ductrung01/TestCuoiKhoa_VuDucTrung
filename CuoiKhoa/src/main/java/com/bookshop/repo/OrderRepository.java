package com.bookshop.repo;

import java.util.Optional;

import com.bookshop.model.Order;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(Long id);
}



