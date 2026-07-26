package com.example.shopapp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

@TableName("user")
public class User implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer userId;
    private String username;
    private String password;
    private String userImg;
    private Integer flag;

    public User() {}
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getUserImg() { return userImg; }
    public void setUserImg(String userImg) { this.userImg = userImg; }
    public Integer getFlag() { return flag; }
    public void setFlag(Integer flag) { this.flag = flag; }
}
