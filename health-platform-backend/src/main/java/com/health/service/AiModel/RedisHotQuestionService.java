package com.health.service.AiModel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class RedisHotQuestionService {
    private static final String HOT_QUESTIONS_KEY = "hot:questions"; // Redis键名
    // 注意：不再设置过期时间，因为数据已实时写入数据库
    // Redis 仅作为缓存和快速查询使用，数据持久化由数据库保证

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 添加问题到Redis热点列表（使用Sorted Set按分数排序）
     * 注意：数据已实时写入数据库，Redis仅用于快速查询和统计
     */
    public void addQuestion(String question) {
        // 使用Sorted Set，分数为访问次数（自动递增）
        redisTemplate.opsForZSet().incrementScore(HOT_QUESTIONS_KEY, question, 1);
        // 不再设置过期时间，因为数据已持久化到数据库
        // 如果Redis数据丢失，可以从数据库重新加载
    }

    /**
     * 获取热点问题列表（仅问题文本）
     */
    public List<String> getHotQuestions(int limit) {
        // 从Sorted Set中获取分数最高的前N个问题
        Set<String> questions = redisTemplate.opsForZSet()
                .reverseRange(HOT_QUESTIONS_KEY, 0, limit - 1);

        return questions != null ? new ArrayList<>(questions) : Collections.emptyList();
    }

    /**
     * 获取热点问题列表（带分数）
     */
    public List<Map.Entry<String, Double>> getHotQuestionsWithScores(int limit) {
        // 1. 获取Redis返回的TypedTuple集合
        Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet()
                .reverseRangeWithScores(HOT_QUESTIONS_KEY, 0L, (long)(limit - 1)); // 修正参数类型

        if (tuples == null) {
            return Collections.emptyList();
        }

        // 2. 将TypedTuple转换为Map.Entry
        List<Map.Entry<String, Double>> result = new ArrayList<>();
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            // 使用AbstractMap.SimpleEntry封装键值对
            result.add(new AbstractMap.SimpleEntry<>(
                    tuple.getValue(),   // 问题文本
                    tuple.getScore()    // 访问次数（分数）
            ));
        }
        return result;
    }

    /**
     * 从数据库同步热点问题到Redis（系统启动时调用）
     */
    public void initFromDatabase(List<String> questions) {
        // 清空现有缓存
        redisTemplate.delete(HOT_QUESTIONS_KEY);

        // 将数据库中的热点问题批量导入Redis（初始分数设为1）
        for (String question : questions) {
            addQuestion(question);
        }
    }
}