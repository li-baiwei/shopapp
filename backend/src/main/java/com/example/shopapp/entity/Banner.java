package com.example.shopapp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

@TableName("banner")
public class Banner implements Serializable {
    @TableId(type = IdType.AUTO)
    private Integer bannerId;
    private String imgurl;

    public Banner() {}
    public Integer getBannerId() { return bannerId; }
    public void setBannerId(Integer bannerId) { this.bannerId = bannerId; }
    public String getImgurl() { return imgurl; }
    public void setImgurl(String imgurl) { this.imgurl = imgurl; }
}
