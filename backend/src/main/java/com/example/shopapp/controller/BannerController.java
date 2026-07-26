package com.example.shopapp.controller;

import com.example.shopapp.common.Result;
import com.example.shopapp.entity.Banner;
import com.example.shopapp.service.BannerService;
import com.example.shopapp.util.RedisUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/banner")
public class BannerController {

    private final BannerService bannerService;
    private final RedisUtils redisUtils;

    private static final String KEY_BANNER_LIST = "banner:list";
    private static final long CACHE_TTL = 1800L;

    public BannerController(BannerService bannerService, RedisUtils redisUtils) {
        this.bannerService = bannerService;
        this.redisUtils = redisUtils;
    }

    @GetMapping("/findBanner")
    @SuppressWarnings("unchecked")
    public Result<List<Banner>> findBanner() {
        List<Banner> cached = (List<Banner>) redisUtils.get(KEY_BANNER_LIST);
        if (cached != null) {
            return Result.success(cached);
        }
        List<Banner> list = bannerService.list();
        redisUtils.set(KEY_BANNER_LIST, list, CACHE_TTL);
        return Result.success(list);
    }
}
