package com.matematch.auth;

import com.matematch.profile.Profile;
import com.matematch.profile.ProfileRepository;
import com.matematch.user.UserAccount;
import com.matematch.user.UserRepository;
import java.util.Map;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, ProfileRepository profiles, PasswordEncoder encoder) {
        this.users = users;
        this.profiles = profiles;
        this.encoder = encoder;
    }

    record RegisterRequest(String email, String password, String displayName) {}

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody RegisterRequest request) {
        if (request.email() == null || !request.email().contains("@")
            || request.password() == null || request.password().length() < 8
            || request.displayName() == null || request.displayName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valid name, email and 8-character password required");
        }
        String email = request.email().trim().toLowerCase();
        if (users.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        UserAccount account = new UserAccount(email, encoder.encode(request.password()),
            request.displayName().trim());
        users.save(account);
        Profile profile = new Profile();
        profile.setUserId(account.getId());
        profile.setDisplayName(account.getDisplayName());
        profiles.save(profile);
        return Map.of("id", account.getId(), "email", account.getEmail(),
            "displayName", account.getDisplayName());
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody RegisterRequest request) {
        String email = request.email() == null ? "" : request.email().trim().toLowerCase();
        UserAccount account = users.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        if (!account.isActive() || !encoder.matches(request.password(), account.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return Map.of("id", account.getId(), "email", account.getEmail(),
            "displayName", account.getDisplayName());
    }

    @org.springframework.web.bind.annotation.GetMapping("/me")
    public Map<String, Object> me(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        UserAccount account = users.findByEmail(principal.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return Map.of("id", account.getId(), "email", account.getEmail(),
            "displayName", account.getDisplayName());
    }
}
