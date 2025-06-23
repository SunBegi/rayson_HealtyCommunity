package com.health.config;

import com.health.service.QianFan.HotQuestionService;
import com.health.service.QianFan.RedisHotQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RedisInitializer implements CommandLineRunner {

    @Autowired
    private HotQuestionService hotQuestionService;
    
    @Autowired
    private RedisHotQuestionService redisService;

    @Override
    public void run(String... args) throws Exception {
        // 应用启动时，从数据库加载历史热门问题到Redis
        System.out.println("正在从数据库加载热门问题到Redis缓存...");
        
        try {
            // 获取数据库中前100个热门问题
            List<String> historyQuestions = hotQuestionService.getHotQuestions(100);
            
            if (!historyQuestions.isEmpty()) {
                redisService.initFromDatabase(historyQuestions);
                System.out.println("成功加载 " + historyQuestions.size() + " 条热门问题到Redis");
            } else {
                System.out.println("数据库中暂无热门问题记录");
            }
        } catch (Exception e) {
            System.err.println("加载热门问题到Redis失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}