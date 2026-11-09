package com.campusease.repository;

import com.campusease.model.Notification;
import com.campusease.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientOrderByCreatedDateDesc(User recipient);
    List<Notification> findByRecipientAndIsReadFalseOrderByCreatedDateDesc(User recipient);
    long countByRecipientAndIsReadFalse(User recipient);
}
