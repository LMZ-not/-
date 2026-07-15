package com.library.mapper;

import com.library.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BorrowMapper {

    int insert(BorrowRecord record);

    /**
     * 归还图书
     */
    int returnBook(@Param("id") Long id);

    /**
     * 查询用户当前借阅记录
     */
    List<BorrowRecord> findByUserId(@Param("userId") Long userId);

    /**
     * 查询所有借阅记录（管理员）
     */
    List<BorrowRecord> findAll();

    /**
     * 查询用户是否已借阅某书且未归还
     */
    BorrowRecord findActiveBorrow(@Param("userId") Long userId, @Param("bookId") Long bookId);

    /**
     * 查询所有当前在借的记录
     */
    List<BorrowRecord> findActiveBorrows();

    /**
     * 根据ID查询
     */
    BorrowRecord findById(@Param("id") Long id);
}
