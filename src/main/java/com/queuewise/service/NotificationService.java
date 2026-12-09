
package com.queuewise.service;

import com.queuewise.entity.Notification;
import com.queuewise.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    NotificationRepository notificationRepository;

    // Insert one notification
    public Notification insert(Notification notification) {
        return notificationRepository.save(notification);
    }

    // Insert multiple notifications
    public List<Notification> insertMany(List<Notification> notificationList) {
        return notificationRepository.saveAll(notificationList);
    }

    // Fetch all notifications
    public List<Notification> fetch() {
        return notificationRepository.findAll();
    }

    // Fetch notification by ID
    public Optional<Notification> fetchById(Long id) {
        return notificationRepository.findById(id);
    }

    // Update notification
    public Notification update(Integer id, Notification notification) {
        notification.setId(id);
        return notificationRepository.save(notification);
    }

    // Delete notification
    public void delete(Long id) {
        notificationRepository.deleteById(id);
    }
}

