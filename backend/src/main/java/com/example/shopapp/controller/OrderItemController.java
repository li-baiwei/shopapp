package com.example.shopapp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.shopapp.common.Result;
import com.example.shopapp.entity.OrderItem;
import com.example.shopapp.service.OrderItemService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/orderItem")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @GetMapping("/findItemByOrderId")
    public Result<List<OrderItem>> findItemByOrderId(@RequestParam Integer orderId) {
        QueryWrapper<OrderItem> wrapper = new QueryWrapper<>();
        wrapper.eq("orderId", orderId);
        List<OrderItem> list = orderItemService.list(wrapper);
        return Result.success(list);
    }
}
