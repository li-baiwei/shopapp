package com.example.shopapp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shopapp.common.Result;
import com.example.shopapp.entity.Cart;
import com.example.shopapp.entity.Goods;
import com.example.shopapp.entity.Order;
import com.example.shopapp.entity.OrderItem;
import com.example.shopapp.service.CartService;
import com.example.shopapp.service.GoodsService;
import com.example.shopapp.service.OrderItemService;
import com.example.shopapp.service.OrderService;
import com.example.shopapp.util.JWTUtils;
import com.example.shopapp.util.RedisUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;
    private final OrderItemService orderItemService;
    private final CartService cartService;
    private final GoodsService goodsService;
    private final RedisUtils redisUtils;

    public OrderController(OrderService orderService, OrderItemService orderItemService,
                           CartService cartService, GoodsService goodsService,
                           RedisUtils redisUtils) {
        this.orderService = orderService;
        this.orderItemService = orderItemService;
        this.cartService = cartService;
        this.goodsService = goodsService;
        this.redisUtils = redisUtils;
    }

    @PostMapping("/addOrder")
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addOrder(@RequestBody Map<String, Object> params,
                              @RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        if (userId == null) return Result.failure("登录已失效，请重新登录");

        List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
        if (items == null || items.isEmpty()) return Result.failure("订单商品不能为空");

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        Set<Integer> cartIdSet = new HashSet<>();

        for (Map<String, Object> item : items) {
            Integer goodsId = parseInt(item.get("goodsId"));
            Integer quantity = parseInt(item.get("quantity"));
            Integer cartId = item.get("cartId") != null ? parseInt(item.get("cartId")) : null;
            if (goodsId == null || quantity == null || quantity <= 0) return Result.failure("商品参数错误");

            Goods goods = goodsService.getById(goodsId);
            if (goods == null) return Result.failure("商品不存在: " + goodsId);
            if (goods.getStock() == null || goods.getStock() < quantity) return Result.failure("库存不足: " + goods.getGoodsName());

            totalPrice = totalPrice.add(goods.getPrice().multiply(BigDecimal.valueOf(quantity)));
            OrderItem orderItem = new OrderItem();
            orderItem.setGoodsId(goodsId);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(goods.getPrice());
            orderItem.setCreateTime(new Date());
            orderItems.add(orderItem);
            if (cartId != null) cartIdSet.add(cartId);
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setTotalPrice(totalPrice);
        order.setCreateTime(new Date());
        order.setPaymentStatus(0);
        orderService.save(order);

        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getOrderId());
            orderItemService.save(orderItem);
            Goods goods = goodsService.getById(orderItem.getGoodsId());
            goods.setStock(goods.getStock() - orderItem.getQuantity());
            goods.setSales(goods.getSales() + orderItem.getQuantity());
            goods.setUpdateTime(new Date());
            goodsService.updateById(goods);
            redisUtils.delete("goods:detail:" + orderItem.getGoodsId());
        }

        redisUtils.deleteByPattern("goods:list:*");
        redisUtils.deleteByPattern("goods:category:*");
        redisUtils.delete("goods:categoryList");
        redisUtils.deleteByPattern("goods:totalPage:*");

        if (!cartIdSet.isEmpty()) {
            QueryWrapper<Cart> cartWrapper = new QueryWrapper<>();
            cartWrapper.in("cart_id", cartIdSet).eq("user_id", userId);
            cartService.remove(cartWrapper);
        } else {
            for (OrderItem orderItem : orderItems) {
                QueryWrapper<Cart> cartWrapper = new QueryWrapper<>();
                cartWrapper.eq("user_id", userId).eq("goods_id", orderItem.getGoodsId());
                cartService.remove(cartWrapper);
            }
        }
        return Result.success(order);
    }

    @PostMapping("/cancelOrder")
    @Transactional(rollbackFor = Exception.class)
    public Result<?> cancelOrder(@RequestBody Order order, @RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        if (userId == null) return Result.failure("登录已失效，请重新登录");
        if (order.getOrderId() == null) return Result.failure("订单ID不能为空");

        Order existOrder = orderService.getById(order.getOrderId());
        if (existOrder == null) return Result.failure("订单不存在");
        if (!existOrder.getUserId().equals(userId)) return Result.failure("无权操作该订单");
        if (existOrder.getPaymentStatus() == 2) return Result.failure("订单已取消，无需重复操作");

        QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
        itemWrapper.eq("orderId", existOrder.getOrderId());
        List<OrderItem> itemList = orderItemService.list(itemWrapper);
        for (OrderItem item : itemList) {
            Goods goods = goodsService.getById(item.getGoodsId());
            if (goods != null) {
                goods.setStock(goods.getStock() + item.getQuantity());
                goods.setSales(goods.getSales() - item.getQuantity());
                goods.setUpdateTime(new Date());
                goodsService.updateById(goods);
                redisUtils.delete("goods:detail:" + item.getGoodsId());
            }
        }
        redisUtils.deleteByPattern("goods:list:*");
        redisUtils.deleteByPattern("goods:category:*");
        redisUtils.delete("goods:categoryList");
        redisUtils.deleteByPattern("goods:totalPage:*");

        existOrder.setPaymentStatus(2);
        orderService.updateById(existOrder);
        return Result.success();
    }

    @GetMapping("/findOrderById")
    public Result<Order> findOrderById(@RequestParam Integer id, @RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        if (userId == null) return Result.failure("登录已失效，请重新登录");
        Order order = orderService.getById(id);
        if (order == null) return Result.success(null);
        if (!order.getUserId().equals(userId)) return Result.failure("无权查看该订单");
        return Result.success(order);
    }

    @GetMapping("/findOrderByUserId")
    public Result<Page<Order>> findOrderByUserId(@RequestHeader("token") String token,
            @RequestParam(defaultValue = "1") Integer pageNum, @RequestParam(defaultValue = "10") Integer pageSize) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        if (userId == null) return Result.failure("登录已失效，请重新登录");
        Page<Order> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("userId", userId).orderByDesc("createTime");
        return Result.success(orderService.page(page, wrapper));
    }

    @GetMapping("/findOrderDetail")
    public Result<Map<String, Object>> findOrderDetail(@RequestParam Integer orderId, @RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        if (userId == null) return Result.failure("登录已失效，请重新登录");
        Order order = orderService.getById(orderId);
        if (order == null) return Result.failure("订单不存在");
        if (!order.getUserId().equals(userId)) return Result.failure("无权查看该订单");

        QueryWrapper<OrderItem> wrapper = new QueryWrapper<>();
        wrapper.eq("orderId", orderId);
        List<OrderItem> items = orderItemService.list(wrapper);

        List<Map<String, Object>> itemList = new ArrayList<>();
        for (OrderItem item : items) {
            Map<String, Object> map = new HashMap<>();
            map.put("itemId", item.getItemId());
            map.put("goodsId", item.getGoodsId());
            map.put("quantity", item.getQuantity());
            map.put("price", item.getPrice());
            map.put("createTime", item.getCreateTime());
            Goods goods = goodsService.getById(item.getGoodsId());
            if (goods != null) { map.put("goodsName", goods.getGoodsName()); map.put("goodsImage", goods.getImage()); }
            itemList.add(map);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("order", order); result.put("items", itemList);
        return Result.success(result);
    }

    @PostMapping("/updateOrderStatus")
    public Result<?> updateOrderStatus(@RequestBody Order order, @RequestHeader("token") String token) {
        Integer userId = JWTUtils.getTokenUserInfo(token);
        if (userId == null) return Result.failure("登录已失效，请重新登录");
        if (order.getOrderId() == null || order.getPaymentStatus() == null) return Result.failure("订单ID和状态不能为空");
        Order existOrder = orderService.getById(order.getOrderId());
        if (existOrder == null) return Result.failure("订单不存在");
        if (!existOrder.getUserId().equals(userId)) return Result.failure("无权操作该订单");
        existOrder.setPaymentStatus(order.getPaymentStatus());
        orderService.updateById(existOrder);
        return Result.success();
    }

    private Integer parseInt(Object value) {
        if (value == null) return null;
        if (value instanceof Integer) return (Integer) value;
        if (value instanceof Number) return ((Number) value).intValue();
        try { return Integer.valueOf(value.toString()); } catch (NumberFormatException e) { return null; }
    }
}
