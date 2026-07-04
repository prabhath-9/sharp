package com.sharp.modules.notification;

import com.sharp.modules.notification.dto.NotificationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    Page<NotificationResponse> listMine(Pageable pageable);

    long unreadCount();

    NotificationResponse markRead(Long id);

    int markAllRead();
}
