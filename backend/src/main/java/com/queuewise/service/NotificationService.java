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
    private NotificationRepository notificationRepository;

    public Notification insert(Notification notification) {
        return notificationRepository.save(notification);
    }

    public List<Notification> insertMany(List<Notification> notificationList) {
        return notificationRepository.saveAll(notificationList);
    }

    public List<Notification> fetch() {
        return notificationRepository.findAll();
    }

    public Optional<Notification> fetchById(Long id) {
        return notificationRepository.findById(id);
    }

    public Notification update(Long id, Notification notification) {
        Notification existing = notificationRepository.findById(id).orElse(null);
        if (existing != null) {
            if (notification.getTitle() != null) existing.setTitle(notification.getTitle());
            if (notification.getMessage() != null) existing.setMessage(notification.getMessage());
            if (notification.getType() != null) existing.setType(notification.getType());
            if (notification.getDeliveryChannel() != null) existing.setDeliveryChannel(notification.getDeliveryChannel());
            if (notification.getIsDelivered() != null) existing.setIsDelivered(notification.getIsDelivered());
            if (notification.getIsAcknowledged() != null) existing.setIsAcknowledged(notification.getIsAcknowledged());
            if (notification.getAcknowledgedAt() != null) existing.setAcknowledgedAt(notification.getAcknowledgedAt());
            return notificationRepository.save(existing);
        }
        return null;
    }

    public void delete(Long id) {
        notificationRepository.deleteById(id);
    }
}
