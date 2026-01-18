package com.health.repository;


import com.health.entity.HotQuestion;
import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HotQuestionRepository extends JpaRepository<HotQuestion, Long> {


    // 查询热度最高的问题
    @Query(value = "SELECT * FROM hot_question ORDER BY count DESC, last_asked DESC LIMIT :limit", nativeQuery = true)
    List<HotQuestion> findTopHotQuestions(@Param("limit") int limit);


    // 根据问题查询
    HotQuestion findByQuestion(String question);

    // 插入新问题（通过 save 方法实现）
    @NotNull
    @Override
    <S extends HotQuestion> S save(@NotNull S entity);

    // 增加问题计数 - 修改为原生SQL语法
    @Modifying
    @Transactional
    @Query(value = "UPDATE hot_question SET count = count + 1, last_asked = CURRENT_TIMESTAMP WHERE id = :id", nativeQuery = true)
    void incrementCount(@Param("id") Long id);

    // 统计总问题数
    @Query("SELECT COUNT(h) FROM HotQuestion h")
    Long countTotalQuestions();

    // 统计今日新增问题数
    @Query(value = "SELECT COUNT(*) FROM hot_question WHERE DATE(last_asked) = CURDATE()", nativeQuery = true)
    Long countTodayQuestions();

    // 获取平均问题热度
    @Query("SELECT AVG(h.count) FROM HotQuestion h")
    Double getAverageQuestionCount();

    // 获取最热门问题的热度
    @Query("SELECT MAX(h.count) FROM HotQuestion h")
    Integer getMaxQuestionCount();

    // 获取问题热度分布统计
    @Query(value = "SELECT " +
           "CASE " +
           "  WHEN count >= 100 THEN '高热度(>=100)' " +
           "  WHEN count >= 50 THEN '中热度(50-99)' " +
           "  WHEN count >= 10 THEN '低热度(10-49)' " +
           "  ELSE '冷门(<10)' " +
           "END as heat_level, " +
           "COUNT(*) as question_count " +
           "FROM hot_question " +
           "GROUP BY " +
           "CASE " +
           "  WHEN count >= 100 THEN '高热度(>=100)' " +
           "  WHEN count >= 50 THEN '中热度(50-99)' " +
           "  WHEN count >= 10 THEN '低热度(10-49)' " +
           "  ELSE '冷门(<10)' " +
           "END", nativeQuery = true)
    List<Object[]> getQuestionHeatDistribution();
}