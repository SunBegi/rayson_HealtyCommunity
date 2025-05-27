package com.health.repository;

import com.health.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT a FROM Notification  a  WHERE a.recipient =:nickname")
    List<Notification> findByRecipientOrderByCreatedAtDesc(String nickname);

    int countByRecipientAndIsReadFalse(String nickname);// 注意 isReadFalse
}