package LaundryTracker.controller;

import LaundryTracker.service.NotificationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost")
public class NotificationController {

    private NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Get all notifications for a user
    @GetMapping("/user/{userId}")
    public java.util.List<java.util.Map<String, Object>> getUserNotifications(
            @PathVariable int userId) {

        return notificationService.getUserNotifications(userId);
    }

    // Get unread notification count
    @GetMapping("/count/{userId}")
    public int countUnreadNotifications(@PathVariable int userId) {
        return notificationService.countUnreadNotifications(userId);
    }

    // Mark all notifications as read
    @PutMapping("/read/{userId}")
    public String markAllAsRead(@PathVariable int userId) {
        notificationService.markAllAsRead(userId);
        return "Notifications marked as read";
    }
}