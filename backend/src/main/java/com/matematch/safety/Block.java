package com.matematch.safety;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("blocks")
public class Block {
    @Id private String id;
    private String blockerId;
    private String blockedId;

    public Block() {}
    public Block(String blockerId, String blockedId) {
        this.blockerId = blockerId;
        this.blockedId = blockedId;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getBlockerId() { return blockerId; }
    public void setBlockerId(String blockerId) { this.blockerId = blockerId; }
    public String getBlockedId() { return blockedId; }
    public void setBlockedId(String blockedId) { this.blockedId = blockedId; }
}
