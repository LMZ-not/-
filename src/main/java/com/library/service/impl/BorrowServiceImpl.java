package com.library.service.impl;

import com.library.entity.BorrowRecord;
import com.library.mapper.BookMapper;
import com.library.mapper.BorrowMapper;
import com.library.service.BorrowService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class BorrowServiceImpl implements BorrowService {

    @Resource
    private BorrowMapper borrowMapper;

    @Resource
    private BookMapper bookMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BorrowRecord borrow(Long userId, Long bookId) {
        // 1. 检查是否已借阅该书且未归还
        BorrowRecord existing = borrowMapper.findActiveBorrow(userId, bookId);
        if (existing != null) {
            throw new RuntimeException("您已借阅此书，请先归还后再借");
        }

        // 2. 原子减少库存（WHERE available_copies > 0 防超借）
        int affected = bookMapper.decreaseAvailableCopies(bookId);
        if (affected == 0) {
            throw new RuntimeException("该书库存不足，暂时无法借阅");
        }

        // 3. 创建借阅记录
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        borrowMapper.insert(record);

        return record;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean returnBook(Long recordId) {
        BorrowRecord record = borrowMapper.findById(recordId);
        if (record == null || !"borrowed".equals(record.getStatus())) {
            throw new RuntimeException("该记录不存在或已归还");
        }

        // 1. 更新借阅记录状态
        borrowMapper.returnBook(recordId);

        // 2. 恢复库存
        bookMapper.increaseAvailableCopies(record.getBookId());

        return true;
    }

    @Override
    public List<BorrowRecord> findByUserId(Long userId) {
        return borrowMapper.findByUserId(userId);
    }

    @Override
    public List<BorrowRecord> findAll() {
        return borrowMapper.findAll();
    }

    @Override
    public List<BorrowRecord> findActiveBorrows() {
        return borrowMapper.findActiveBorrows();
    }
}
