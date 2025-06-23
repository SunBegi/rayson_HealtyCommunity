package com.health.repository;


import com.health.entity.HotQuestion;
import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HotQuestionRepository extends CrudRepository<HotQuestion, Long> {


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
}