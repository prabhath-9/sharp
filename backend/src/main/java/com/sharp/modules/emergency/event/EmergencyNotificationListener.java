package com.sharp.modules.emergency.event;

import com.sharp.modules.emergency.Severity;
import com.sharp.modules.notification.Notification;
import com.sharp.modules.notification.NotificationRepository;
import com.sharp.modules.notification.NotificationSeverity;
import com.sharp.modules.notification.NotificationType;
import com.sharp.modules.user.RoleName;
import com.sharp.modules.user.User;
import com.sharp.modules.user.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Observer: reacts to emergency-domain events by writing notifications, decoupled
 * from the triage transaction itself. Runs on the {@code sharpTaskExecutor} pool
 * after the triggering transaction commits, so it never notifies about a case
 * that ultimately rolled back.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EmergencyNotificationListener {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Async("sharpTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRegistered(EmergencyRegisteredEvent event) {
        if (event.severity() != Severity.CRITICAL) {
            return;
        }
        List<User> admins = userRepository.findByRoles_Name(RoleName.ADMIN);
        for (User admin : admins) {
            notificationRepository.save(Notification.builder()
                    .recipientUserId(admin.getId())
                    .type(NotificationType.EMERGENCY)
                    .title("Critical case arrived")
                    .message("%s — %s".formatted(event.patientName(), event.emergencyType()))
                    .severity(NotificationSeverity.CRITICAL)
                    .relatedEntityType("EMERGENCY_CASE")
                    .relatedEntityId(event.emergencyCaseId())
                    .build());
        }
        log.info("Notified {} admin(s) of critical emergency case #{}", admins.size(), event.emergencyCaseId());
    }

    @Async("sharpTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAssigned(EmergencyAssignedEvent event) {
        if (event.doctorUserId() == null) {
            return; // doctor has no linked login account to notify
        }
        notificationRepository.save(Notification.builder()
                .recipientUserId(event.doctorUserId())
                .type(NotificationType.DOCTOR)
                .title("New emergency assigned")
                .message("You are attending %s".formatted(event.patientName()))
                .severity(NotificationSeverity.WARNING)
                .relatedEntityType("EMERGENCY_CASE")
                .relatedEntityId(event.emergencyCaseId())
                .build());
        log.info("Notified doctor user #{} of emergency case #{}", event.doctorUserId(), event.emergencyCaseId());
    }
}
