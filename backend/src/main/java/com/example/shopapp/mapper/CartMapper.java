package com.example.shopapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.shopapp.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartMapper extends BaseMapper<Cart> {
}
