package com.bookshop.service;

import java.util.Optional;

import com.bookshop.model.Book;
import com.bookshop.model.Cart;
import com.bookshop.model.CartItem;
import com.bookshop.model.User;
import com.bookshop.repo.BookRepository;
import com.bookshop.repo.CartRepository;

public class CartService {
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;

    public CartService(CartRepository cartRepository, BookRepository bookRepository) {
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
    }

    public Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart c = new Cart(user);
            return cartRepository.save(c);
        });
    }

    public Cart addToCart(User user, Long bookId, int requestedQuantity) {
        if (requestedQuantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }

        Cart cart = getOrCreateCart(user);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("book not found"));

        int allowed = Math.min(requestedQuantity, Math.max(book.getStockQuantity(), 0));
        if (allowed == 0) return cart;

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getBook().getId().equals(bookId))
                .findFirst();

        if (existing.isPresent()) {
            CartItem ci = existing.get();
            int newQty = Math.min(ci.getQuantity() + allowed, book.getStockQuantity());
            ci.setQuantity(newQty);
        } else {
            cart.getItems().add(new CartItem(book, allowed));
        }
        return cartRepository.save(cart);
    }

}