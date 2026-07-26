package com.example.shopapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.shopapp.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
