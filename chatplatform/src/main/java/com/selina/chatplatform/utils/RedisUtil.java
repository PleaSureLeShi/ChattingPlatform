package com.selina.chatplatform.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    @Autowired
    public RedisUtil(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public List<Object> get(String key) {
        return redisTemplate.opsForList().range(key, 0, -1);
    }

    public void set(String key, Object value) {
        redisTemplate.opsForList().rightPush(key, value);
        redisTemplate.expire(key, 7, TimeUnit.DAYS); // 新增过期时间
    }
}
