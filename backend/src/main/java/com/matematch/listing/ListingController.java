package com.matematch.listing;

import com.matematch.profile.Profile;
import com.matematch.profile.ProfileRepository;
import com.matematch.user.UserRepository;
import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/listings")
public class ListingController {
    private final ListingRepository listings;
    private final ProfileRepository profiles;
    private final UserRepository users;

    public ListingController(ListingRepository listings, ProfileRepository profiles, UserRepository users) {
        this.listings = listings;
        this.profiles = profiles;
        this.users = users;
    }

    @GetMapping
    public List<Map<String, Object>> list(@RequestParam(required = false) String area,
                                           @RequestParam(required = false) Integer maxRent,
                                           @RequestParam(required = false) String roomType,
                                           Principal principal) {
        Profile profile = principal == null ? null : profiles.findByUserId(
            users.findByEmail(principal.getName()).orElseThrow().getId()).orElse(null);
        return listings.findAll().stream()
            .filter(Listing::isActive)
            .filter(listing -> area == null || listing.getArea().toLowerCase().contains(area.toLowerCase()))
            .filter(listing -> maxRent == null || listing.getRent() <= maxRent)
            .filter(listing -> roomType == null ||
                listing.getRoomType().equalsIgnoreCase(roomType))
            .map(listing -> {
                Map<String, Object> result = new LinkedHashMap<>();
                result.put("id", listing.getId());
                result.put("title", listing.getTitle());
                result.put("area", listing.getArea());
                result.put("rent", listing.getRent());
                result.put("deposit", listing.getDeposit() == null ? 0 : listing.getDeposit());
                result.put("roomType", listing.getRoomType());
                result.put("moveInDate", listing.getMoveInDate() == null ? "" : listing.getMoveInDate());
                result.put("description", listing.getDescription() == null ? "" : listing.getDescription());
                result.put("imageUrl", listing.getImageUrl() == null ? "" : listing.getImageUrl());
                result.put("amenities", listing.getAmenities());
                result.put("houseRules", listing.getHouseRules());
                result.put("ownerId", listing.getOwnerId());
                result.put("match", score(profile, listing));
                return result;
            })
            .toList();
    }

    @GetMapping("/{id}")
    public Listing get(@PathVariable String id) {
        return listings.findById(id).filter(Listing::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
    }

    @PostMapping
    public Listing create(@RequestBody Listing listing, Principal principal) {
        validate(listing);
        listing.setOwnerId(currentUserId(principal));
        listing.setId(null);
        listing.setActive(true);
        return listings.save(listing);
    }

    @PutMapping("/{id}")
    public Listing update(@PathVariable String id, @RequestBody Listing update, Principal principal) {
        Listing listing = owned(id, principal);
        validate(update);
        update.setId(listing.getId());
        update.setOwnerId(listing.getOwnerId());
        update.setActive(listing.isActive());
        update.setCreatedAt(listing.getCreatedAt());
        return listings.save(update);
    }

    @PatchMapping("/{id}/deactivate")
    public Listing deactivate(@PathVariable String id, Principal principal) {
        Listing listing = owned(id, principal);
        listing.setActive(false);
        return listings.save(listing);
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable String id, Principal principal) {
        Listing listing = owned(id, principal);
        listings.delete(listing);
        return Map.of("deleted", true);
    }

    @GetMapping("/mine")
    public List<Listing> mine(Principal principal) {
        return listings.findByOwnerId(currentUserId(principal));
    }

    private Listing owned(String id, Principal principal) {
        Listing listing = listings.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
        if (!listing.getOwnerId().equals(currentUserId(principal))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not the listing owner");
        }
        return listing;
    }

    private String currentUserId(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmail(principal.getName()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).getId();
    }

    private void validate(Listing listing) {
        if (listing.getTitle() == null || listing.getTitle().isBlank()
            || listing.getArea() == null || listing.getArea().isBlank()
            || listing.getRent() == null || listing.getRent() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Title, area and positive rent are required");
        }
    }

    private int score(Profile profile, Listing listing) {
        if (profile == null) return 82;
        double budgetFit = profile.getMonthlyBudget() == null ? 0.7 :
            1.0 - Math.min(1.0, Math.abs((double) listing.getRent() - profile.getMonthlyBudget())
                / Math.max(profile.getMonthlyBudget(), listing.getRent()));
        double locationFit = profile.getArea() == null ? 0.7 :
            listing.getArea().equalsIgnoreCase(profile.getArea()) ? 1.0 : 0.65;
        double lifestyleFit = "TIDY".equals(profile.getCleanliness()) ? 0.9 : 0.75;
        double preferenceFit = "NON_SMOKING".equals(profile.getSmokingPreference()) ? 0.9 : 0.8;
        double routineFit = "HYBRID".equals(profile.getWorkRoutine()) ? 0.85 : 0.75;
        return (int) Math.round((budgetFit * 0.25 + locationFit * 0.20 +
            lifestyleFit * 0.25 + preferenceFit * 0.15 + routineFit * 0.15) * 100);
    }
}
