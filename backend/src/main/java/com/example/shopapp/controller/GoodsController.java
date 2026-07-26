package com.example.shopapp.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.shopapp.common.Result;
import com.example.shopapp.entity.Goods;
import com.example.shopapp.service.GoodsService;
import com.example.shopapp.util.RedisUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/goods")
public class GoodsController {

    private final GoodsService goodsService;
    private final RedisUtils redisUtils;

    /** 商品详情缓存前缀 */
    private static final String KEY_GOODS_DETAIL = "goods:detail:";
    /** 商品列表缓存前缀 */
    private static final String KEY_GOODS_LIST = "goods:list:";
    /** 分类列表缓存前缀 */
    private static final String KEY_GOODS_CATEGORY = "goods:category:";
    /** 缓存过期时间：30分钟 */
    private static final long CACHE_TTL = 1800L;

    public GoodsController(GoodsService goodsService, RedisUtils redisUtils) {
        this.goodsService = goodsService;
        this.redisUtils = redisUtils;
    }

    @GetMapping("/findAllGoods")
    @SuppressWarnings("unchecked")
    public Result<Page<Goods>> findAllGoods(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        String cacheKey = KEY_GOODS_LIST + pageNum + ":" + pageSize;
        Page<Goods> cached = (Page<Goods>) redisUtils.get(cacheKey);
        if (cached != null) {
            return Result.success(cached);
        }
        Page<Goods> page = new Page<>(pageNum, pageSize);
        Page<Goods> result = goodsService.page(page);
        redisUtils.set(cacheKey, result, CACHE_TTL);
        return Result.success(result);
    }

    @GetMapping("/findTotalPage")
    public Result<Integer> findTotalPage(@RequestParam(defaultValue = "10") Integer pageSize) {
        String cacheKey = "goods:totalPage:" + pageSize;
        Object cached = redisUtils.get(cacheKey);
        if (cached != null) {
            return Result.success((Integer) cached);
        }
        long count = goodsService.count();
        int totalPage = (int) Math.ceil((double) count / pageSize);
        redisUtils.set(cacheKey, totalPage, CACHE_TTL);
        return Result.success(totalPage);
    }

    @GetMapping("/findById")
    @SuppressWarnings("unchecked")
    public Result<Goods> findById(@RequestParam Integer id) {
        String cacheKey = KEY_GOODS_DETAIL + id;
        Goods cached = (Goods) redisUtils.get(cacheKey);
        if (cached != null) {
            return Result.success(cached);
        }
        Goods goods = goodsService.getById(id);
        if (goods != null) {
            redisUtils.set(cacheKey, goods, CACHE_TTL);
        }
        return Result.success(goods);
    }

    @GetMapping("/findByKey")
    public Result<Page<Goods>> findByKey(
            @RequestParam String key,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 搜索结果不缓存，实时性要求高
        Page<Goods> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.like("goods_name", key).or().like("brand", key);
        Page<Goods> result = goodsService.page(page, wrapper);
        return Result.success(result);
    }

    @GetMapping("/findByNameCount")
    public Result<Integer> findByNameCount(@RequestParam String key) {
        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.like("goods_name", key).or().like("brand", key);
        int count = (int) goodsService.count(wrapper);
        return Result.success(count);
    }

    @GetMapping("/findCategoryList")
    @SuppressWarnings("unchecked")
    public Result<Map<String, List<Goods>>> findCategoryList() {
        String cacheKey = "goods:categoryList";
        Map<String, List<Goods>> cached = (Map<String, List<Goods>>) redisUtils.get(cacheKey);
        if (cached != null) {
            return Result.success(cached);
        }
        List<Goods> allGoods = goodsService.list();
        Map<String, List<Goods>> categoryMap = new HashMap<>();
        for (Goods goods : allGoods) {
            String category = goods.getCategory();
            categoryMap.computeIfAbsent(category, k -> new ArrayList<>()).add(goods);
        }
        redisUtils.set(cacheKey, categoryMap, CACHE_TTL);
        return Result.success(categoryMap);
    }

    @GetMapping("/findByCategory")
    @SuppressWarnings("unchecked")
    public Result<List<Goods>> findByCategory(@RequestParam String category) {
        String cacheKey = KEY_GOODS_CATEGORY + category;
        List<Goods> cached = (List<Goods>) redisUtils.get(cacheKey);
        if (cached != null) {
            return Result.success(cached);
        }
        QueryWrapper<Goods> wrapper = new QueryWrapper<>();
        wrapper.eq("category", category);
        List<Goods> list = goodsService.list(wrapper);
        redisUtils.set(cacheKey, list, CACHE_TTL);
        return Result.success(list);
    }
}
