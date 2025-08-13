package com.health.repository;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
/**
 * @Author: 黄日盛
 * @ClassName: UserRepository
 * @Description: 用户数据访问层
 * @Date: 2025-03-18 19:19
 * @Version: 1.0
 *
 * 通过继承JpaRepository，UserRepository自动获得了许多常用的CRUD操作方法，例如save()、findById()、findAll()、deleteById()等。
 */
// UserRepository.java

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByPhone(String phone);

    boolean existsByPhone(String phone);

    @EntityGraph(attributePaths = "nickname")
    Optional<User> findByNickname(String nickname);

    /*通过昵称模糊查询*/
    List<User> findByNicknameContainingIgnoreCase(String phone);


    User searchUserPasswordByPhone(String keyword);

    List<User> findByNicknameContaining(String auditor);

    // 统计有文章的用户数量（活跃用户）
    @Query("SELECT COUNT(DISTINCT u) FROM User u WHERE EXISTS (SELECT 1 FROM Articles a WHERE a.author = u)")
    Long countActiveUsers();

    // 统计今日新增用户数
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt BETWEEN :startTime AND :endTime")
    Long countUsersByCreatedAtBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}

