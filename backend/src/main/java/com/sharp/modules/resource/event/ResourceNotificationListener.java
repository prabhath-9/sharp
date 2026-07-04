package com.sharp.modules.resource.event;

import com.sharp.modules.notification.Notification;
import com.sharp.modules.notification.NotificationRepository;
import com.sharp.modules.notification.NotificationSeverity;
import com.sharp.modules.notification.NotificationType;
import com.sharp.modules.resource.ResourceStatus;
import com.sharp.modules.user.RoleName;
import com.sharp.modules.user.User;
import com.sharp.modules.user.UserRepository;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Observer: writes a notification for ADMIN + PHARMACIST users when stock gets low. */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResourceNotificationListener {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Async("sharpTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onLowStock(ResourceLowStockEvent event) {
        Set<User> recipients = new LinkedHashSet<>();
        recipients.addAll(userRepository.findByRoles_Name(RoleName.ADMIN));
        recipients.addAll(userRepository.findByRoles_Name(RoleName.PHARMACIST));

        NotificationSeverity severity = event.newStatus() == ResourceStatus.OUT_OF_STOCK
                ? NotificationSeverity.CRITICAL
                : NotificationSeverity.WARNING;
        String title = event.newStatus() == ResourceStatus.OUT_OF_STOCK
                ? "Resource out of stock" : "Resource running low";

        for (User user : recipients) {
            notificationRepository.save(Notification.builder()
                    .recipientUserId(user.getId())
                    .type(NotificationType.RESOURCE)
                    .title(title)
                    .message("%s — %d remaining".formatted(event.resourceName(), event.availableQuantity()))
                    .severity(severity)
                    .relatedEntityType("RESOURCE")
                    .relatedEntityId(event.resourceId())
                    .build());
        }
        log.info("Notified {} user(s) of {} status for resource '{}'",
                recipients.size(), event.newStatus(), event.resourceName());
    }
}
