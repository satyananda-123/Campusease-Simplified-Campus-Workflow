package com.campusease.service;

import com.campusease.model.Notification;
import com.campusease.model.User;
import com.campusease.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public Notification sendNotification(User recipient, String title, String message, String linkUrl) {
        if (recipient == null) return null;

        Notification notification = new Notification(recipient, title, message, linkUrl);
        Notification saved = notificationRepository.save(notification);

        // Simulated Automatic Email Dispatcher logging
        logger.info("[EMAIL NOTIFICATION SENT] To: {} <{}> | Title: {} | Message: {}",
                recipient.getName(), recipient.getEmail(), title, message);

        return saved;
    }

    public List<Notification> getUserNotifications(User recipient) {
        return notificationRepository.findByRecipientOrderByCreatedDateDesc(recipient);
    }

    public List<Notification> getUnreadNotifications(User recipient) {
        return notificationRepository.findByRecipientAndIsReadFalseOrderByCreatedDateDesc(recipient);
    }

    public long getUnreadCount(User recipient) {
        return notificationRepository.countByRecipientAndIsReadFalse(recipient);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setIsRead(true);
            notificationRepository.save(n);
        });
    }

    @Transactional
    public void markAllAsRead(User recipient) {
        List<Notification> unread = notificationRepository.findByRecipientAndIsReadFalseOrderByCreatedDateDesc(recipient);
        for (Notification n : unread) {
            n.setIsRead(true);
        }
        notificationRepository.saveAll(unread);
    }
}
