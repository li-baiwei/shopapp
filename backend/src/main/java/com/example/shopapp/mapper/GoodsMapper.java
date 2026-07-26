package com.example.shopapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.shopapp.entity.Goods;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
}
