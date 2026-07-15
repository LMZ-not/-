package com.library.service;

import com.library.entity.Book;

import java.util.List;

public interface BookService {

    List<Book> findAll();

    List<Book> search(String keyword);

    Book findById(Long id);

    boolean add(Book book);

    boolean update(Book book);

    boolean delete(Long id);
}
