package com.bookshop.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import com.bookshop.model.CartItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

import com.bookshop.model.Book;
import com.bookshop.model.Cart;
import com.bookshop.model.User;
import com.bookshop.repo.BookRepository;
import com.bookshop.repo.CartRepository;

public class CartServiceTest {

    @Test
    void addToCart_caps_quantity_at_stock() {
        // Arrange
        User user = new User();
        user.setId(1L);
        user.setUsername("u");

        Book book = new Book();
        book.setId(1L);
        book.setTitle("A");
        book.setPrice(10);
        book.setStockQuantity(3);

        Cart cart = new Cart();
        cart.setUser(user);

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(cart));
        when(cartRepo.save(cart)).thenReturn(cart);
        when(bookRepo.findById(1L)).thenReturn(Optional.of(book));

        CartService service = new CartService(cartRepo, bookRepo);

        // Act
        Cart result = service.addToCart(user, 1L, 10);

        // Assert
        assertThat(result.getItems().get(0).getQuantity(), equalTo(3));
    }

    @Test
    void getOrCreateCart_creates_new_cart_when_absent() {
        // Arrange
        User user = new User();
        user.setId(1L);

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.empty());
        // save trả về chính cart được truyền vào
        when(cartRepo.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        CartService service = new CartService(cartRepo, bookRepo);

        // Act
        Cart result = service.getOrCreateCart(user);

        // Assert
        assertThat(result.getUser(), equalTo(user));
        assertThat(result.getItems().size(), equalTo(0));
        verify(cartRepo).findByUser(user);
        verify(cartRepo).save(any(Cart.class));
        verifyNoMoreInteractions(cartRepo, bookRepo);
    }

    @Test
    void getOrCreateCart_returns_existing_cart_when_present() {
        // Arrange
        User user = new User();
        user.setId(1L);

        Cart existing = new Cart(user);

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(existing));

        CartService service = new CartService(cartRepo, bookRepo);

        // Act
        Cart result = service.getOrCreateCart(user);

        // Assert
        assertThat(result, equalTo(existing));          // trả về đúng giỏ đã có
        verify(cartRepo).findByUser(user);              // có gọi find
        verify(cartRepo, never()).save(Mockito.any());  // KHÔNG tạo mới/lưu mới
        verifyNoInteractions(bookRepo);                 // không đụng tới bookRepo
    }

    @Test
    void addToCart_adds_new_item_when_item_not_exist() {
        // Arrange
        User user = new User();
        user.setId(1L);

        Book book = new Book();
        book.setId(10L);
        book.setTitle("A");
        book.setPrice(10);
        book.setStockQuantity(5);

        Cart cart = new Cart(user); // giỏ rỗng

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepo.findById(10L)).thenReturn(Optional.of(book));
        when(cartRepo.save(cart)).thenReturn(cart);

        CartService service = new CartService(cartRepo, bookRepo);

        // Act
        Cart result = service.addToCart(user, 10L, 2);

        // Assert
        assertThat(result.getItems().size(), equalTo(1));
        assertThat(result.getItems().get(0).getBook(), equalTo(book));
        assertThat(result.getItems().get(0).getQuantity(), equalTo(2));
        verify(cartRepo).findByUser(user);
        verify(bookRepo).findById(10L);
        verify(cartRepo).save(cart);
        verifyNoMoreInteractions(cartRepo, bookRepo);
    }

    @Test
    void addToCart_increments_quantity_when_item_exists_and_within_stock() {
        // Arrange
        User user = new User(); user.setId(1L);

        Book book = new Book();
        book.setId(10L);
        book.setTitle("A");
        book.setPrice(10);
        book.setStockQuantity(10);

        Cart cart = new Cart(user);
        cart.getItems().add(new CartItem(book, 3));

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepo.findById(10L)).thenReturn(Optional.of(book));
        when(cartRepo.save(cart)).thenReturn(cart);

        CartService service = new CartService(cartRepo, bookRepo);

        // Act
        Cart result = service.addToCart(user, 10L, 4); // cộng thêm 4

        // Assert
        assertThat(result.getItems().get(0).getQuantity(), equalTo(7)); // 3 + 4 = 7
        verify(cartRepo).findByUser(user);
        verify(bookRepo).findById(10L);
        verify(cartRepo).save(cart);
        verifyNoMoreInteractions(cartRepo, bookRepo);
    }

    @Test
    void addToCart_caps_total_quantity_when_existing_plus_requested_exceeds_stock() {
        // Arrange
        User user = new User(); user.setId(1L);

        Book book = new Book();
        book.setId(10L);
        book.setTitle("A");
        book.setPrice(10);
        book.setStockQuantity(3); // trần = 3

        Cart cart = new Cart(user);
        cart.getItems().add(new CartItem(book, 2)); // đang có 2/3

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepo.findById(10L)).thenReturn(Optional.of(book));
        when(cartRepo.save(cart)).thenReturn(cart);

        CartService service = new CartService(cartRepo, bookRepo);

        // Act
        Cart result = service.addToCart(user, 10L, 2); // yêu cầu +2 => tổng 4 nhưng phải cap = 3

        // Assert
        assertThat(result.getItems().get(0).getQuantity(), equalTo(3));
        verify(cartRepo).findByUser(user);
        verify(bookRepo).findById(10L);
        verify(cartRepo).save(cart);
        verifyNoMoreInteractions(cartRepo, bookRepo);
    }

    @Test
    void addToCart_returns_cart_unchanged_when_book_stock_zero() {
        // Arrange
        User user = new User(); user.setId(1L);

        Book book = new Book();
        book.setId(10L);
        book.setTitle("A");
        book.setPrice(10);
        book.setStockQuantity(0); // stock = 0

        Cart cart = new Cart(user); // giỏ rỗng

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepo.findById(10L)).thenReturn(Optional.of(book));

        CartService service = new CartService(cartRepo, bookRepo);

        // Act
        Cart result = service.addToCart(user, 10L, 5); // yêu cầu 5 nhưng stock = 0

        // Assert
        assertThat(result.getItems().size(), equalTo(0));   // không thêm item nào
        verify(cartRepo, never()).save(any());              // không gọi save vì không thay đổi
        verify(cartRepo).findByUser(user);
        verify(bookRepo).findById(10L);
        verifyNoMoreInteractions(cartRepo, bookRepo);
    }

    @Test
    void addToCart_does_not_increase_when_already_at_stock() {
        // Arrange
        User user = new User(); user.setId(1L);

        Book book = new Book();
        book.setId(10L);
        book.setTitle("A");
        book.setPrice(10);
        book.setStockQuantity(3); // stock = 3

        Cart cart = new Cart(user);
        cart.getItems().add(new CartItem(book, 3)); // đã full stock

        CartRepository cartRepo = Mockito.mock(CartRepository.class);
        BookRepository bookRepo = Mockito.mock(BookRepository.class);

        when(cartRepo.findByUser(user)).thenReturn(Optional.of(cart));
        when(bookRepo.findById(10L)).thenReturn(Optional.of(book));
        when(cartRepo.save(cart)).thenReturn(cart);

        CartService service = new CartService(cartRepo, bookRepo);

        // Act
        Cart result = service.addToCart(user, 10L, 5); // yêu cầu thêm 5 nhưng đã ở stock

        // Assert
        assertThat(result.getItems().get(0).getQuantity(), equalTo(3)); // giữ nguyên 3
    }

    // // Negative

    @ParameterizedTest(name = "requestedQuantity={0} -> throws IllegalArgumentException")
    @ValueSource(ints = {0, -1})
    void addToCart_throws_when_quantity_non_positive(int qty) {
        // Arrange
        User user = new User(); user.setId(1L);

        CartRepository cartRepo = mock(CartRepository.class);
        BookRepository bookRepo = mock(BookRepository.class);

        CartService service = new CartService(cartRepo, bookRepo);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.addToCart(user, 10L, qty));

        // Không chạm repo nào vì fail ngay từ đầu
        verifyNoInteractions(cartRepo, bookRepo);
    }
}
