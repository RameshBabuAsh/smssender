package com.meesho.smssender.repository;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BlockedNumberRepository {

    private static final String BLOCKED_SET_KEY = "blocked_numbers";

    private final RedisTemplate<String, String> redisTemplate;

    public BlockedNumberRepository(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isBlocked(String mobileNumber) {
        if (mobileNumber == null || mobileNumber.isBlank()) {
            throw new IllegalArgumentException("Mobile number cannot be null or empty");
        }
        Boolean member = redisTemplate
                .opsForSet()
                .isMember(BLOCKED_SET_KEY, mobileNumber);
        return Boolean.TRUE.equals(member);
    }
}
