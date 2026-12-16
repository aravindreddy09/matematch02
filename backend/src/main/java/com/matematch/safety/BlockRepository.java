package com.matematch.safety;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BlockRepository extends MongoRepository<Block, String> {
    List<Block> findByBlockerId(String blockerId);
}
