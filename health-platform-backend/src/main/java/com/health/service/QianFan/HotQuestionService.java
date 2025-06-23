package com.health.service.QianFan;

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

        try {
            // 1. 实时更新 Redis 热度
            redisService.addQuestion(question.trim());
        } catch (Exception e) {
            logger.error("记录热门问题到Redis失败: {}", question, e);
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

    // 每日0点从 Redis 同步热门问题到数据库
    @Scheduled(cron = "0 0 0 * * ?") // 每天0点执行
    public void syncHotQuestionsToDatabase() {
        try {
            logger.info("开始同步热门问题到数据库...");

            // 1. 从 Redis 获取热门问题（带分数）
            List<Map.Entry<String, Double>> hotQuestions = redisService.getHotQuestionsWithScores(100);

            // 2. 批量更新数据库
            for (Map.Entry<String, Double> entry : hotQuestions) {
                String question = entry.getKey();
                int count = entry.getValue().intValue();
                updateOrInsertQuestion(question, count);
            }

            logger.info("热门问题同步完成，共同步 {} 条数据", hotQuestions.size());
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
