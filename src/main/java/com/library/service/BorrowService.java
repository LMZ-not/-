package com.library.service;

import com.library.entity.BorrowRecord;

import java.util.List;

public interface BorrowService {

    /**
     * 借阅图书（事务：减少库存 + 创建借阅记录）
     * @return 借阅记录ID，失败返回null
     */
    BorrowRecord borrow(Long userId, Long bookId);

    /**
     * 归还图书（事务：更新记录 + 恢复库存）
     */
    boolean returnBook(Long recordId);

    /**
     * 查询用户借阅记录
     */
    List<BorrowRecord> findByUserId(Long userId);

    /**
     * 查询所有借阅记录（管理员）
     */
    List<BorrowRecord> findAll();

    /**
     * 查询所有在借记录
     */
    List<BorrowRecord> findActiveBorrows();
}
