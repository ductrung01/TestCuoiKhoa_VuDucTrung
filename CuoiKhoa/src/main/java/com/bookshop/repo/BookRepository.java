package com.bookshop.repo;

import java.util.Optional;

import com.bookshop.model.Book;

public interface BookRepository {
    Optional<Book> findById(Long id);
    Book save(Book book);
}



