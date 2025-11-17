package com.health.service.AiModel;

import com.health.entity.HotQuestion;
import com.health.repository.HotQuestionRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HotQuestionService {
    @Autowired
    private HotQuestionRepository hotQuestionRepository;

    @Autowired
    private RedisHotQuestionService redisService;

    private static final Logger logger = LoggerFactory.getLogger(HotQuestionService.class);

    // 系统启动时初始化
    @PostConstruct
    public void init() {
        try {
            // 从数据库获取热点问题
            List<HotQuestion> dbQuestions = hotQuestionRepository.findTopHotQuestions(100);
            List<String> questions = dbQuestions.stream()
                    .map(HotQuestion::getQuestion)
                    .collect(Collectors.toList());

            // 同步到Redis
            redisService.initFromDatabase(questions);
            logger.info("从数据库初始化热点问题到Redis完成，共 {} 条数据", questions.size());
        } catch (Exception e) {
            logger.error("初始化热点问题失败", e);
        }
    }

    @Transactional
    public void recordQuestion(String question) {
        if (question == null || question.trim().isEmpty()) return;

        String trimmedQuestion = question.trim();
        
        try {
            // 1. 实时更新 Redis 热度（用于快速查询和统计）
            redisService.addQuestion(trimmedQuestion);
            
            // 2. 实时写入数据库（确保数据持久化）
            // 先检查数据库中是否存在该问题
            HotQuestion existing = hotQuestionRepository.findByQuestion(trimmedQuestion);
            
            if (existing != null) {
                // 问题已存在，更新计数和最后询问时间
                existing.setCount(existing.getCount() + 1);
                existing.setLastAsked(new java.sql.Timestamp(System.currentTimeMillis()));
                hotQuestionRepository.save(existing);
                logger.debug("更新热门问题计数: {}, 新计数: {}", trimmedQuestion, existing.getCount());
            } else {
                // 新问题，插入数据库
                HotQuestion newQuestion = new HotQuestion();
                newQuestion.setQuestion(trimmedQuestion);
                newQuestion.setCount(1);
                newQuestion.setLastAsked(new java.sql.Timestamp(System.currentTimeMillis()));
                hotQuestionRepository.save(newQuestion);
                logger.debug("新增热门问题: {}", trimmedQuestion);
            }
        } catch (Exception e) {
            // 如果数据库写入失败，记录错误但不影响主流程
            // Redis 中的数据会在定时任务中同步到数据库
            logger.error("记录热门问题失败: {}, 错误: {}", trimmedQuestion, e.getMessage(), e);
        }
    }

    // 优先从 Redis 获取热门问题，如果Redis没有数据则从数据库获取
    public List<String> getHotQuestions(int limit) {
        List<String> questions = redisService.getHotQuestions(limit);

        // 如果Redis中没有数据，从数据库获取并同步到Redis
        if (questions.isEmpty()) {
            logger.warn("Redis中没有热点问题数据，从数据库获取");
            List<HotQuestion> dbQuestions = hotQuestionRepository.findTopHotQuestions(limit);
            questions = dbQuestions.stream()
                    .map(HotQuestion::getQuestion)
                    .collect(Collectors.toList());

            // 同步到Redis
            redisService.initFromDatabase(questions);
        }

        return questions;
    }

    // 每日0点从 Redis 同步热门问题到数据库（作为数据一致性保障）
    // 注意：由于现在已实现实时写入数据库，此定时任务主要用于：
    // 1. 数据一致性校验和修复
    // 2. 批量更新热度统计（如果Redis中的热度与数据库不一致）
    @Scheduled(cron = "0 0 0 * * ?") // 每天0点执行
    public void syncHotQuestionsToDatabase() {
        try {
            logger.info("开始同步热门问题到数据库（数据一致性保障）...");

            // 1. 从 Redis 获取热门问题（带分数）
            List<Map.Entry<String, Double>> hotQuestions = redisService.getHotQuestionsWithScores(100);

            // 2. 批量更新数据库（确保Redis和数据库数据一致）
            int updatedCount = 0;
            for (Map.Entry<String, Double> entry : hotQuestions) {
                String question = entry.getKey();
                int redisCount = entry.getValue().intValue();
                
                // 检查数据库中的计数，如果Redis中的计数更大，则更新数据库
                HotQuestion existing = hotQuestionRepository.findByQuestion(question);
                if (existing != null) {
                    // 如果Redis中的计数大于数据库，说明可能有遗漏，更新数据库
                    if (redisCount > existing.getCount()) {
                        existing.setCount(redisCount);
                        existing.setLastAsked(new java.sql.Timestamp(System.currentTimeMillis()));
                        hotQuestionRepository.save(existing);
                        updatedCount++;
                    }
                } else {
                    // 如果数据库中没有但Redis中有，说明是异常情况，补充到数据库
                    updateOrInsertQuestion(question, redisCount);
                    updatedCount++;
                }
            }

            logger.info("热门问题同步完成，共同步/更新 {} 条数据", updatedCount);
        } catch (Exception e) {
            logger.error("同步热门问题到数据库失败", e);
        }
    }

    // 更新或插入问题（私有方法）
    private void updateOrInsertQuestion(String question, int count) {
        try {
            HotQuestion existing = hotQuestionRepository.findByQuestion(question);
            if (existing != null) {
                // 更新现有问题
                existing.setCount(count);
                existing.setLastAsked(new java.sql.Timestamp(System.currentTimeMillis()));
                hotQuestionRepository.save(existing);
            } else {
                // 插入新问题
                HotQuestion newQuestion = new HotQuestion();
                newQuestion.setQuestion(question);
                newQuestion.setCount(count);
                newQuestion.setLastAsked(new java.sql.Timestamp(System.currentTimeMillis()));
                hotQuestionRepository.save(newQuestion);
            }
        } catch (Exception e) {
            logger.error("更新数据库问题失败: {}", question, e);
        }
    }
}
