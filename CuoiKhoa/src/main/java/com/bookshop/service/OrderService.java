package com.bookshop.service;

import java.util.ArrayList;
import java.util.List;

import com.bookshop.model.Book;
import com.bookshop.model.Cart;
import com.bookshop.model.CartItem;
import com.bookshop.model.Order;
import com.bookshop.model.User;
import com.bookshop.repo.BookRepository;
import com.bookshop.repo.CartRepository;
import com.bookshop.repo.OrderRepository;

public class OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository, BookRepository bookRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
    }

    public Order placeOrder(User user) {
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new IllegalStateException("cart not found"));
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("cart is empty");
        }

        // Copy items từ cart sang order
        List<CartItem> orderItems = new ArrayList<>();
        for (CartItem i : cart.getItems()) {
            orderItems.add(new CartItem(i.getBook(), i.getQuantity()));
        }

        Order order = new Order();
        order.setUser(user);
        order.setItems(orderItems);
        order.setStatus(Order.Status.COMPLETED); // checkout thành công

        // Trừ tồn kho
        for (CartItem item : order.getItems()) {
            Book book = item.getBook();
            int newStock = book.getStockQuantity() - item.getQuantity();
            if (newStock < 0) newStock = 0;
            book.setStockQuantity(newStock);
            bookRepository.save(book);
        }

        // Xoá sạch giỏ
        cart.getItems().clear();
        cartRepository.save(cart);

        return orderRepository.save(order);
    }

    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("order not found"));

        if (order.getStatus() == Order.Status.CANCELED) {
            return order;
        }

        // Hoàn lại tồn kho
        for (CartItem item : order.getItems()) {
            Book book = item.getBook();
            book.setStockQuantity(book.getStockQuantity() + item.getQuantity());
            bookRepository.save(book);
        }
        order.setStatus(Order.Status.CANCELED);
        return orderRepository.save(order);
    }
}
