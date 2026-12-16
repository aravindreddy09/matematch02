package com.matematch.config;

import com.matematch.listing.Listing;
import com.matematch.listing.ListingRepository;
import com.matematch.profile.Profile;
import com.matematch.profile.ProfileRepository;
import com.matematch.user.UserAccount;
import com.matematch.user.UserRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedData(UserRepository users, ProfileRepository profiles,
                               ListingRepository listings, PasswordEncoder encoder) {
        return args -> {
            UserAccount priya = users.findByEmail("priya@matematch.demo").orElseGet(() ->
                users.save(new UserAccount("priya@matematch.demo",
                    encoder.encode("Demo1234"), "Priya Sharma")));
            if (profiles.findByUserId(priya.getId()).isEmpty()) {
                Profile profile = new Profile();
                profile.setUserId(priya.getId());
                profile.setDisplayName("Priya Sharma");
                profile.setOccupation("Product designer");
                profile.setBio("I love calm homes, good coffee and thoughtful design.");
                profile.setArea("Koramangala");
                profile.setMonthlyBudget(22000);
                profile.setMoveInDate("2027-01-15");
                profiles.save(profile);
            }
            UserAccount host = users.findByEmail("aarav@matematch.demo").orElseGet(() ->
                users.save(new UserAccount("aarav@matematch.demo",
                    encoder.encode("Demo1234"), "Aarav Mehta")));
            if (profiles.findByUserId(host.getId()).isEmpty()) {
                Profile profile = new Profile();
                profile.setUserId(host.getId());
                profile.setDisplayName("Aarav Mehta");
                profile.setOccupation("Software engineer");
                profile.setArea("Koramangala");
                profile.setMonthlyBudget(20000);
                profiles.save(profile);
            }

            if (listings.count() == 0) {
                Listing one = listing(host.getId(), "Sunny room near the lake", "Koramangala",
                    18000, "PRIVATE", "2027-01-10",
                    "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267",
                    List.of("Furnished", "Wi-Fi"), List.of("No smoking", "Pets welcome"));
                Listing two = listing(priya.getId(), "Calm apartment for creatives", "Indiranagar",
                    22000, "PRIVATE", "2027-02-01",
                    "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2",
                    List.of("Furnished", "Balcony"), List.of("No smoking", "Vegetarian"));
                Listing three = listing(priya.getId(), "Modern flat with garden", "HSR Layout",
                    16000, "SHARED", "2027-01-20",
                    "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688",
                    List.of("Garden", "Wi-Fi"), List.of("Quiet after 10 PM"));
                listings.saveAll(List.of(one, two, three));
            }
        };
    }

    private Listing listing(String ownerId, String title, String area, int rent, String roomType,
                            String moveInDate, String imageUrl, List<String> amenities,
                            List<String> houseRules) {
        Listing listing = new Listing();
        listing.setOwnerId(ownerId);
        listing.setTitle(title);
        listing.setArea(area);
        listing.setRent(rent);
        listing.setDeposit(rent);
        listing.setRoomType(roomType);
        listing.setMoveInDate(moveInDate);
        listing.setDescription("A comfortable, thoughtfully managed home for compatible flatmates.");
        listing.setImageUrl(imageUrl);
        listing.setAmenities(amenities);
        listing.setHouseRules(houseRules);
        return listing;
    }
}
