package com.matematch.interest;

import com.matematch.listing.Listing;
import com.matematch.listing.ListingRepository;
import com.matematch.notification.Notification;
import com.matematch.notification.NotificationRepository;
import com.matematch.user.UserRepository;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/interests")
public class InterestController {
    private final InterestRepository interests;
    private final ListingRepository listings;
    private final NotificationRepository notifications;
    private final UserRepository users;

    public InterestController(InterestRepository interests, ListingRepository listings,
                              NotificationRepository notifications, UserRepository users) {
        this.interests = interests;
        this.listings = listings;
        this.notifications = notifications;
        this.users = users;
    }

    @PostMapping
    public Interest sendInterest(@RequestParam String listingId, Principal principal) {
        Listing listing = listings.findById(listingId).filter(Listing::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing unavailable"));
        String senderId = currentUserId(principal);
        if (listing.getOwnerId().equals(senderId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot send interest to your own listing");
        }
        boolean duplicate = interests.findBySenderIdAndListingIdAndStatus(senderId, listingId, "PENDING").isPresent();
        if (duplicate) throw new ResponseStatusException(HttpStatus.CONFLICT, "Active interest already exists");
        Interest interest = new Interest();
        interest.setSenderId(senderId);
        interest.setRecipientId(listing.getOwnerId());
        interest.setListingId(listingId);
        interests.save(interest);
        notifications.save(new Notification(listing.getOwnerId(), "INTEREST",
            "A new interest request was received."));
        return interest;
    }

    @GetMapping("/sent")
    public List<Interest> sent(Principal principal) {
        return interests.findBySenderId(currentUserId(principal));
    }

    @GetMapping("/received")
    public List<Interest> received(Principal principal) {
        return interests.findByRecipientId(currentUserId(principal));
    }

    @PatchMapping("/{id}/accept")
    public Interest accept(@PathVariable String id, Principal principal) {
        Interest interest = recipientInterest(id, principal);
        interest.setStatus("ACCEPTED");
        interests.save(interest);
        notifications.save(new Notification(interest.getSenderId(), "CONNECTION",
            "Your interest request was accepted."));
        return interest;
    }

    @PatchMapping("/{id}/reject")
    public Interest reject(@PathVariable String id, Principal principal) {
        Interest interest = recipientInterest(id, principal);
        interest.setStatus("REJECTED");
        interests.save(interest);
        return interest;
    }

    @PatchMapping("/{id}/withdraw")
    public Interest withdraw(@PathVariable String id, Principal principal) {
        Interest interest = interests.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interest not found"));
        if (!interest.getSenderId().equals(currentUserId(principal))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not the sender");
        }
        interest.setStatus("WITHDRAWN");
        return interests.save(interest);
    }

    private Interest recipientInterest(String id, Principal principal) {
        Interest interest = interests.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interest not found"));
        if (!interest.getRecipientId().equals(currentUserId(principal))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not the recipient");
        }
        if (!"PENDING".equals(interest.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Interest is no longer pending");
        }
        return interest;
    }

    private String currentUserId(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmail(principal.getName()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).getId();
    }
}
