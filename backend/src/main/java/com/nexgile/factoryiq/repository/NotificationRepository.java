package com.nexgile.factoryiq.repository;

import com.nexgile.factoryiq.entity.Notification;

public interface NotificationRepository extends BaseRepository<Notification> {
    /** Used to avoid raising the same unread alert twice. */
    boolean existsByTitleAndCustomerIdAndReadFlagFalse(String title, Long customerId);
}
