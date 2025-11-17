package com.health.repository;

import com.health.entity.UserBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserBlockRepository extends JpaRepository<UserBlock, Long> {
    @Query("SELECT COUNT(b) > 0 FROM UserBlock b WHERE b.blockerId = :blockerId AND b.blockedId = :blockedId")
    boolean existsByBlockerIdAndBlockedId(@Param("blockerId") Long blockerId, @Param("blockedId") Long blockedId);

    void deleteByBlockerIdAndBlockedId(Long blockerId, Long blockedId);

    @Query("SELECT b.blockedId FROM UserBlock b WHERE b.blockerId = :blockerId")
    java.util.List<Long> findBlockedIdsByBlocker(@Param("blockerId") Long blockerId);

    @Query("SELECT b.blockerId FROM UserBlock b WHERE b.blockedId = :blockedId")
    java.util.List<Long> findWhoBlockedMe(@Param("blockedId") Long blockedId);
}


