package com.health.repository;

import com.health.entity.Follow;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Long> {
    // 查询用户的所有粉丝
    List<Follow> findByFollowingNickname(String nickname);

    boolean existsByFollowerAndFollowing(User follower, User following);

    boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);

    void deleteByFollowerIdAndFollowingId(Long followerId, Long followingId);

    void deleteByFollowerAndFollowing(User follower, User following);

    // 查询某个用户的粉丝（followers）
    List<Follow> findByFollowingId(Long followingId);



}