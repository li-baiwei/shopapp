package com.example.shopapp.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtils {

    private static final Logger log = LoggerFactory.getLogger(RedisUtils.class);
    private final RedisTemplate<String, Object> redisTemplate;

    public RedisUtils(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void set(String key, Object value, long timeout) {
        try { redisTemplate.opsForValue().set(key, value, timeout, TimeUnit.SECONDS); }
        catch (Exception e) { log.warn("Redis写入失败 key={}, err={}", key, e.getMessage()); }
    }

    public void set(String key, Object value) {
        try { redisTemplate.opsForValue().set(key, value); }
        catch (Exception e) { log.warn("Redis写入失败 key={}, err={}", key, e.getMessage()); }
    }

    public Object get(String key) {
        try { return redisTemplate.opsForValue().get(key); }
        catch (Exception e) { log.warn("Redis读取失败 key={}, err={}", key, e.getMessage()); return null; }
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        Object val = get(key);
        if (val == null) return null;
        try { return (T) val; }
        catch (ClassCastException e) { log.warn("Redis缓存类型转换失败 key={}, err={}", key, e.getMessage()); return null; }
    }

    public Boolean delete(String key) {
        try { return redisTemplate.delete(key); }
        catch (Exception e) { log.warn("Redis删除失败 key={}, err={}", key, e.getMessage()); return false; }
    }

    public Long deleteByPattern(String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys == null || keys.isEmpty()) return 0L;
            return redisTemplate.delete(keys);
        } catch (Exception e) { log.warn("Redis批量删除失败 pattern={}, err={}", pattern, e.getMessage()); return 0L; }
    }

    public Boolean hasKey(String key) {
        try { return redisTemplate.hasKey(key); }
        catch (Exception e) { log.warn("Redis检查key失败 key={}, err={}", key, e.getMessage()); return false; }
    }

    public Boolean expire(String key, long timeout) {
        try { return redisTemplate.expire(key, timeout, TimeUnit.SECONDS); }
        catch (Exception e) { log.warn("Redis设置过期失败 key={}, err={}", key, e.getMessage()); return false; }
    }
}
