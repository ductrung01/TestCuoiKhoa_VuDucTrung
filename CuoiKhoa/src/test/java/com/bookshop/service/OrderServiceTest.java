package com.bookshop.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import com.bookshop.model.Book;
import com.bookshop.model.Cart;
import com.bookshop.model.CartItem;
import com.bookshop.model.Order;
import com.bookshop.model.User;
import com.bookshop.repo.BookRepository;
import com.bookshop.repo.CartRepository;
import com.bookshop.repo.OrderRepository;

public class OrderServiceTest {

    @Test
    void placeOrder_deducts_inventory_and_clears_cart() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("u");

        Book book = new Book();
        book.setId(1L);
        book.setTitle("A");
        book.setPrice(10);
        book.setStockQuantity(5);

        Cart cart = new Cart(user);
        cart.getItems().add(new CartItem(book, 2));

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);
        OrderRepository orderRepo = Mockito.mock(OrderRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepo.save(cart)).thenReturn(cart);
        when(bookRepo.save(book)).thenReturn(book);
        when(orderRepo.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderService service = new OrderService(orderRepo, cartRepo, bookRepo);

        // Act
        Order order = service.placeOrder(user);

        // Assert
        assertThat(book.getStockQuantity(), equalTo(3));
        assertThat(cart.getItems().size(), equalTo(0));
        assertThat(order.getItems().size(), equalTo(1));
        assertThat(order.getStatus(), equalTo(Order.Status.COMPLETED));
    }

    @Test
    void cancelOrder_restores_inventory_and_sets_status_canceled() {
        // Arrange
        Book book = new Book();
        book.setId(1L);
        book.setTitle("A");
        book.setPrice(10);
        book.setStockQuantity(3);

        Order order = new Order();
        order.setId(7L);
        order.setItems(List.of(new CartItem(book, 2)));
        order.setStatus(Order.Status.COMPLETED);

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);
        OrderRepository orderRepo = Mockito.mock(OrderRepository.class);

        when(orderRepo.findById(7L)).thenReturn(Optional.of(order));
        when(bookRepo.save(book)).thenReturn(book);
        when(orderRepo.save(order)).thenReturn(order);

        OrderService service = new OrderService(orderRepo, cartRepo, bookRepo);

        // Act
        Order canceled = service.cancelOrder(7L);

        // Assert
        assertThat(book.getStockQuantity(), equalTo(5));
        assertThat(canceled.getStatus(), equalTo(Order.Status.CANCELED));
    }

    // // Negative

    @Test
    void placeOrder_throws_when_cart_not_found() {
        // Arrange
        User user = new User(); user.setId(1L);

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);
        OrderRepository orderRepo = Mockito.mock(OrderRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.empty());

        OrderService service = new OrderService(orderRepo, cartRepo, bookRepo);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> service.placeOrder(user));

        verify(cartRepo).findByUser(user);
        verifyNoInteractions(bookRepo, orderRepo);
    }

    @Test
    void placeOrder_throws_when_cart_empty() {
        // Arrange
        User user = new User(); user.setId(1L);
        Cart emptyCart = new Cart(user); // items rỗng

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);
        OrderRepository orderRepo = Mockito.mock(OrderRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(emptyCart));

        OrderService service = new OrderService(orderRepo, cartRepo, bookRepo);

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> service.placeOrder(user));

        verify(cartRepo).findByUser(user);
        verifyNoMoreInteractions(cartRepo);
        verifyNoInteractions(bookRepo, orderRepo);
    }

    @Test
    void cancelOrder_throws_when_order_not_found() {
        // Arrange
        Long orderId = 99L;

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);
        OrderRepository orderRepo = Mockito.mock(OrderRepository.class);

        when(orderRepo.findById(orderId)).thenReturn(Optional.empty());

        OrderService service = new OrderService(orderRepo, cartRepo, bookRepo);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.cancelOrder(orderId));

        verify(orderRepo).findById(orderId);
        verifyNoInteractions(bookRepo, cartRepo);
    }
}
