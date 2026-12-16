package com.matematch.profile;

import com.matematch.user.UserAccount;
import com.matematch.user.UserRepository;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileRepository profiles;
    private final UserRepository users;

    public ProfileController(ProfileRepository profiles, UserRepository users) {
        this.profiles = profiles;
        this.users = users;
    }

    @GetMapping
    public Profile get(Principal principal) {
        UserAccount user = current(principal);
        return profiles.findByUserId(user.getId())
            .orElseGet(() -> create(user));
    }

    @PutMapping
    public Profile update(@RequestBody Profile update, Principal principal) {
        UserAccount user = current(principal);
        Profile profile = profiles.findByUserId(user.getId()).orElseGet(() -> create(user));
        update.setId(profile.getId());
        update.setUserId(user.getId());
        if (update.getDisplayName() == null || update.getDisplayName().isBlank()) {
            update.setDisplayName(user.getDisplayName());
        }
        if (update.getMonthlyBudget() != null && update.getMonthlyBudget() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Budget cannot be negative");
        }
        return profiles.save(update);
    }

    private UserAccount current(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmail(principal.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private Profile create(UserAccount user) {
        Profile profile = new Profile();
        profile.setUserId(user.getId());
        profile.setDisplayName(user.getDisplayName());
        return profiles.save(profile);
    }
}
