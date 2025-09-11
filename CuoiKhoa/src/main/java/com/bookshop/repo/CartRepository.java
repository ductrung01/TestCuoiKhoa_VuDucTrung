package com.bookshop.repo;

import java.util.Optional;

import com.bookshop.model.Cart;
import com.bookshop.model.User;

public interface CartRepository {
    Optional<Cart> findByUser(User user);
    Cart save(Cart cart);
}



