package com.library.mapper;

import com.library.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BookMapper {

    List<Book> findAll();

    List<Book> search(@Param("keyword") String keyword);

    Book findById(@Param("id") Long id);

    int insert(Book book);

    int update(Book book);

    int deleteById(@Param("id") Long id);

    /**
     * 原子减少可借数量（防超借）
     * @return 受影响行数，0表示库存不足
     */
    int decreaseAvailableCopies(@Param("id") Long id);

    /**
     * 归还时增加可借数量
     */
    int increaseAvailableCopies(@Param("id") Long id);

    /**
     * 统计在借数量（某本书当前被借出且未归还的记录数）
     */
    int countActiveBorrows(@Param("bookId") Long bookId);
}
