package com.dormrepair.module.notification.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dormrepair.module.notification.entity.Notification;

public interface NotificationService {
    Page<Notification> page(int page, int size, Long userId);
    long unreadCount(Long userId);
    void markAsRead(Long id, Long userId);
    void markAllAsRead(Long userId);
    void send(Long userId, String title, String content, String type, Long relatedId);
}
