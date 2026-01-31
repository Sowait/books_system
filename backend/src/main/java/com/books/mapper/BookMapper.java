package com.books.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.books.entity.Book;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookMapper extends BaseMapper<Book> {

    @Select("SELECT tag_name FROM book_tags WHERE book_id = #{bookId}")
    List<String> selectTagNamesByBookId(@Param("bookId") Long bookId);
}
