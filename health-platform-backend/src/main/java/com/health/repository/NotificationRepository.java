package com.health.repository;

import com.health.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT a FROM Notification  a  WHERE a.recipient =:nickname")
    List<Notification> findByRecipientOrderByCreatedAtDesc(String nickname);

    int countByRecipientAndIsReadFalse(String nickname);// 注意 isReadFalse

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.recipient = :recipient AND n.isRead = false")
    int markAllReadByRecipient(@Param("recipient") String recipient);

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.recipient = :recipient")
    int deleteAllByRecipient(@Param("recipient") String recipient);

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.createdAt < :sevenDaysAgo")
    int deleteByCreatedAtBefore(@Param("sevenDaysAgo") LocalDateTime sevenDaysAgo);
}