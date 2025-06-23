package com.health.enums;

/**
 * 文章点赞等 Redis 键常量
 */

public enum RedisKeys {
    ARTICLE_LIKE_COUNT("article:like:count:%d"),
    ARTICLE_COMMENT_COUNT("article:comment:count:%d"),
    USER_FOLLOWER_COUNT("user:follower:count:%d"),
    ARTICLE_COLLECT_COUNT("article:collect:count:%d"),
    PROCESSED_OPERATIONS("processed:operations:%s");

    private final String keyPattern;

    RedisKeys(String keyPattern) {
        this.keyPattern = keyPattern;
    }

    public String getKeyPattern() {
        return keyPattern;
    }
}