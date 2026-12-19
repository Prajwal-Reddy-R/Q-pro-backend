
package com.queuewise.Service;

import com.queuewise.Entity.Notification;
import com.queuewise.Repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    NotificationRepository notificationRepository;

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

        Notification existingNotification =
                notificationRepository.findById(id).orElse(null);

        if (existingNotification != null) {

            existingNotification.setTenantId(notification.getTenantId());
            existingNotification.setBranchId(notification.getBranchId());
            existingNotification.setTokenId(notification.getTokenId());
            existingNotification.setCustomerId(notification.getCustomerId());
            existingNotification.setType(notification.getType());
            existingNotification.setTitle(notification.getTitle());
            existingNotification.setMessage(notification.getMessage());
            existingNotification.setDeliveryChannel(notification.getDeliveryChannel());
            existingNotification.setIsDelivered(notification.getIsDelivered());
            existingNotification.setIsAcknowledged(notification.getIsAcknowledged());
            existingNotification.setAcknowledgedAt(notification.getAcknowledgedAt());

            return notificationRepository.save(existingNotification);
        }

        return null;
    }

    public void delete(Long id) {
        notificationRepository.deleteById(id);
    }
}

