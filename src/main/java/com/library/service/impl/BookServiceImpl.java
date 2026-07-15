package com.library.service.impl;

import com.library.entity.Book;
import com.library.mapper.BookMapper;
import com.library.service.BookService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class BookServiceImpl implements BookService {

    @Resource
    private BookMapper bookMapper;

    @Override
    public List<Book> findAll() {
        return bookMapper.findAll();
    }

    @Override
    public List<Book> search(String keyword) {
        return bookMapper.search(keyword);
    }

    @Override
    public Book findById(Long id) {
        return bookMapper.findById(id);
    }

    @Override
    public boolean add(Book book) {
        if (book.getTotalCopies() == null || book.getTotalCopies() < 1) {
            book.setTotalCopies(1);
        }
        if (book.getAvailableCopies() == null) {
            book.setAvailableCopies(book.getTotalCopies());
        }
        return bookMapper.insert(book) > 0;
    }

    @Override
    public boolean update(Book book) {
        // 更新时同步可借数量：如果总库存变了，按比例调整
        Book existing = bookMapper.findById(book.getId());
        if (existing != null) {
            int diff = book.getTotalCopies() - existing.getTotalCopies();
            book.setAvailableCopies(existing.getAvailableCopies() + diff);
            if (book.getAvailableCopies() < 0) {
                book.setAvailableCopies(0);
            }
        }
        return bookMapper.update(book) > 0;
    }

    @Override
    public boolean delete(Long id) {
        // 检查是否有未归还的借阅记录
        int activeCount = bookMapper.countActiveBorrows(id);
        if (activeCount > 0) {
            return false; // 有未归还记录，不能删除
        }
        return bookMapper.deleteById(id) > 0;
    }
}
