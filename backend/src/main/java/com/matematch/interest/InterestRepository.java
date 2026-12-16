package com.matematch.interest;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InterestRepository extends MongoRepository<Interest, String> {
    List<Interest> findBySenderId(String senderId);
    List<Interest> findByRecipientId(String recipientId);
    Optional<Interest> findBySenderIdAndListingIdAndStatus(String senderId, String listingId, String status);
}
