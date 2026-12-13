package com.hostelhub.service;

import com.hostelhub.dto.NotificationResponse;
import com.hostelhub.entity.Account;
import com.hostelhub.entity.AccountRole;
import com.hostelhub.entity.NotificationRecord;
import com.hostelhub.exception.ResourceNotFoundException;
import com.hostelhub.repository.AccountRepository;
import com.hostelhub.repository.NotificationRecordRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificationService {

    private final AccountRepository accountRepository;
    private final NotificationRecordRepository notificationRepository;

    public NotificationService(
            AccountRepository accountRepository,
            NotificationRecordRepository notificationRepository
    ) {
        this.accountRepository = accountRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getForAccount(Long accountId) {
        return notificationRepository.findAllByAccount_IdOrderByCreatedAtDesc(accountId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    public NotificationResponse markRead(Long accountId, Long notificationId) {
        NotificationRecord notification = notificationRepository
                .findByIdAndAccount_Id(notificationId, accountId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification with ID " + notificationId + " was not found."
                ));
        notification.markRead();
        return NotificationResponse.from(notificationRepository.save(notification));
    }

    public void notifyStudent(Long studentId, String title, String message) {
        accountRepository.findByStudent_Id(studentId)
                .ifPresent(account -> saveNotification(account, title, message));
    }

    public void notifyStaff(String title, String message) {
        List<NotificationRecord> notifications = new ArrayList<>();
        for (AccountRole role : List.of(AccountRole.ADMIN, AccountRole.WARDEN)) {
            for (Account account : accountRepository.findAllByRole(role)) {
                notifications.add(new NotificationRecord(account, title, message));
            }
        }
        notificationRepository.saveAll(notifications);
    }

    private void saveNotification(Account account, String title, String message) {
        notificationRepository.save(new NotificationRecord(account, title, message));
    }
}
