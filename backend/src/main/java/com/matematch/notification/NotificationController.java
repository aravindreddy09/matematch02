package com.matematch.notification;

import com.matematch.user.UserRepository;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository notifications;
    private final UserRepository users;

    public NotificationController(NotificationRepository notifications, UserRepository users) {
        this.notifications = notifications;
        this.users = users;
    }

    @GetMapping
    public List<Notification> list(Principal principal) {
        return notifications.findByUserIdOrderByCreatedAtDesc(currentUserId(principal));
    }

    @PatchMapping("/{id}/read")
    public Notification read(@PathVariable String id, Principal principal) {
        Notification notification = notifications.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!notification.getUserId().equals(currentUserId(principal))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        notification.setRead(true);
        return notifications.save(notification);
    }

    private String currentUserId(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmail(principal.getName()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).getId();
    }
}
