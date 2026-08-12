package com.example.goodreads.service;

import java.util.*;
import com.example.goodreads.repository.BookRepository;
import com.example.goodreads.model.Book;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import com.example.goodreads.model.BookRowMapper;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class BookH2Service implements BookRepository {

    @Autowired
    private JdbcTemplate db;

    @Override
    public ArrayList<Book> getBooks() {
        List<Book> getQuery = db.query("Select * from book", new BookRowMapper());
        ArrayList<Book> books = new ArrayList<Book>(getQuery);
        return books;
    }

    @Override
    public Book getBookById(int bookId) {
        try {
            String sql = "select * from book where id = ?";
            Book book = db.queryForObject(sql, new BookRowMapper(), bookId);
            return book;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public Book addBook(Book book) {
        db.update("insert into book(name,imageUrl) values (?,?)", book.getName(), book.getImageUrl());
        return db.queryForObject("select * from book where name = ? and imageUrl = ?", new BookRowMapper(),
                book.getName(), book.getImageUrl());
    }

    @Override
    public Book updateBook(int bookId, Book book) {
        if (book.getName() != null) {
            db.update("update book set name = ? where id =?", book.getName(), bookId);
        }
        if (book.getImageUrl() != null) {
            db.update("update book set imageUrl = ? where id =?", book.getImageUrl(), bookId);
        }
        return getBookById(bookId);
    }

    @Override
    public void deleteBook(int bookId) {
        db.update("Delete from book where id=?", bookId);
        throw new ResponseStatusException(HttpStatus.NO_CONTENT);
    }

}