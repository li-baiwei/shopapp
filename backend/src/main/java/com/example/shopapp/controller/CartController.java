package com.example.shopapp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.shopapp.common.Result;
import com.example.shopapp.entity.Cart;
import com.example.shopapp.entity.Goods;
import com.example.shopapp.service.CartService;
import com.example.shopapp.service.GoodsService;
import com.example.shopapp.util.JWTUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final GoodsService goodsService;

    public CartController(CartService cartService, GoodsService goodsService) {
        this.cartService = cartService;
        this.goodsService = goodsService;
    }

    @PostMapping("/addCart")
    public Result<?> addCart(@RequestBody Cart cart, @RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        cart.setUserId(userId);
        cart.setCreateTime(new Date());

        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("goods_id", cart.getGoodsId());
        Cart existCart = cartService.getOne(wrapper);

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + cart.getQuantity());
            cartService.updateById(existCart);
        } else {
            cartService.save(cart);
        }
        return Result.success();
    }

    @PostMapping("/removeCart")
    public Result<?> removeCart(@RequestBody Cart cart, @RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("cart_id", cart.getCartId());
        cartService.remove(wrapper);
        return Result.success();
    }

    @PostMapping("/changeQuantity")
    public Result<?> changeQuantity(@RequestBody Cart cart, @RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("cart_id", cart.getCartId());
        Cart existCart = cartService.getOne(wrapper);
        if (existCart != null) {
            existCart.setQuantity(cart.getQuantity());
            cartService.updateById(existCart);
        }
        return Result.success();
    }

    @GetMapping("/findAllCart")
    public Result<List<Cart>> findAllCart(@RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<Cart> list = cartService.list(wrapper);

        for (Cart c : list) {
            Goods goods = goodsService.getById(c.getGoodsId());
            if (goods != null) {
                c.setGoodsImage(goods.getImage());
                c.setGoodsPrice(goods.getPrice());
                c.setGoodsName(goods.getGoodsName());
            }
        }
        return Result.success(list);
    }

    @GetMapping("/findCartCountById")
    public Result<Integer> findCartCountById(@RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        int count = (int) cartService.count(wrapper);
        return Result.success(count);
    }
}
