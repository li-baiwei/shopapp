package com.example.shopapp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.shopapp.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
