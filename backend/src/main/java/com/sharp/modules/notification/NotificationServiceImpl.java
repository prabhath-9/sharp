package com.sharp.modules.notification;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.common.security.CurrentUser;
import com.sharp.modules.notification.dto.NotificationResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper mapper;

    @Override
    public Page<NotificationResponse> listMine(Pageable pageable) {
        return notificationRepository
                .findByRecipientUserIdOrderByCreatedAtDesc(CurrentUser.id(), pageable)
                .map(mapper::toResponse);
    }

    @Override
    public long unreadCount() {
        return notificationRepository.countByRecipientUserIdAndReadFalse(CurrentUser.id());
    }

    @Override
    @Transactional
    public NotificationResponse markRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", id));
        if (!notification.getRecipientUserId().equals(CurrentUser.id())) {
            throw new BusinessRuleException("This notification does not belong to you");
        }
        notification.setRead(true);
        return mapper.toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public int markAllRead() {
        List<Notification> unread = notificationRepository.findByRecipientUserIdAndReadFalse(CurrentUser.id());
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
        return unread.size();
    }
}
