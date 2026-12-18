package com.queuewise.controller;

import com.queuewise.entity.Notification;
import com.queuewise.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * DEVELOPER 4 - Notification CRUD (/notification/*)
 * LINKING NOTE: References tenantId & branchId (Dev 1), tokenId (Dev 3), customerId (Dev 4).
 * FRONTEND LINK: Used by dev4-analytics-feedback/api/notificationApi.js
 */
@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/insert")
    public Notification insert(@RequestBody Notification notification) {
        return notificationService.insert(notification);
    }

    @PostMapping("/insertmany")
    public List<Notification> insertMany(@RequestBody List<Notification> notificationList) {
        return notificationService.insertMany(notificationList);
    }

    @GetMapping("/fetch")
    public List<Notification> fetch() {
        return notificationService.fetch();
    }

    @GetMapping("/fetchbyid/{id}")
    public Optional<Notification> fetchById(@PathVariable Long id) {
        return notificationService.fetchById(id);
    }

    @PutMapping("/update/{id}")
    public Notification update(@PathVariable Long id, @RequestBody Notification notification) {
        return notificationService.update(id, notification);
    }

    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        notificationService.delete(id);
        return "Notification deleted successfully";
    }
}
