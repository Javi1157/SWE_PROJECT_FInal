package LaundryTracker.service;

import LaundryTracker.repository.NotificationRepository;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Create and save a notification
    public void sendNotification(int userId, int bookingId) {
        String message = "Your laundry booking has finished.";
        notificationRepository.addNotification(userId, bookingId, message);
    }

    // Get notifications for a user
    public java.util.List<java.util.Map<String, Object>> getUserNotifications(int userId) {
        return notificationRepository.getUserNotifications(userId);
    }

    // Get the number of unread notifications
    public int countUnreadNotifications(int userId) {
        return notificationRepository.countUnreadNotifications(userId);
    }

    // Mark all notifications as read
    public void markAllAsRead(int userId) {
        notificationRepository.markAllAsRead(userId);
    }

    // Retry notifications that haven't been saved yet
    public void retryMissingNotifications() {
        java.util.List<java.util.Map<String, Object>> missingNotifications =
                notificationRepository.getMissingNotifications();

        for (java.util.Map<String, Object> notification : missingNotifications) {
            int bookingId = ((Number) notification.get("booking_id")).intValue();
            int userId = ((Number) notification.get("user_id")).intValue();

            try {
                sendNotification(userId, bookingId);
            } catch (Exception e) {
                System.err.println(
                    "Could not send notification for booking " + bookingId
                );
            }
        }
    }
}