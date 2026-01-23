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

    Optional<User> findByEmail(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmail(String email);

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

    //查找是否注册人脸
    @Query("select count(u) from User u where u.isFace = 1 AND u.phone = :phone")
    long countByIsFaceAndPhone(@Param("phone") String phone);
    
    // 根据昵称或手机号搜索用户（分页）
    @Query("SELECT u FROM User u WHERE u.nickname LIKE %:nickname% OR u.phone LIKE %:phone%")
    org.springframework.data.domain.Page<User> findByNicknameContainingOrPhoneContaining(
        @Param("nickname") String nickname, 
        @Param("phone") String phone, 
        org.springframework.data.domain.Pageable pageable);
    
    // 根据昵称、手机号或邮箱搜索用户（分页，支持模糊搜索）
    @Query("SELECT u FROM User u WHERE u.nickname LIKE %:keyword% OR u.phone LIKE %:phoneKeyword% OR u.email LIKE %:emailKeyword%")
    org.springframework.data.domain.Page<User> findByNicknameContainingOrPhoneContainingOrEmailContaining(
        @Param("keyword") String keyword,
        @Param("phoneKeyword") String phoneKeyword,
        @Param("emailKeyword") String emailKeyword,
        org.springframework.data.domain.Pageable pageable);
    
    // 统计有健康记录的用户数量（活跃用户）
    @Query("SELECT COUNT(DISTINCT u) FROM User u WHERE EXISTS (SELECT 1 FROM HealthData hd WHERE hd.user = u)")
    Long countUsersWithHealthData();
    
    // 获取关注量最多的用户（优质博主）
    @Query("SELECT u FROM User u WHERE EXISTS (SELECT 1 FROM Articles a WHERE a.author = u) ORDER BY u.followerCount DESC")
    List<User> findTopUsersByFollowerCount(org.springframework.data.domain.Pageable pageable);

    // 根据 QQ openid 查找用户
    Optional<User> findByQqOpenid(String qqOpenid);

    // 根据微信 openid 查找用户
    Optional<User> findByWxOpenid(String wxOpenid);
}

