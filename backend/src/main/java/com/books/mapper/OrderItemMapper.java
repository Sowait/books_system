package com.books.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.books.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}