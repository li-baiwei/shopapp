package com.example.shopapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.shopapp.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
