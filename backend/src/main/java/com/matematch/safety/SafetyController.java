package com.matematch.safety;

import com.matematch.user.UserRepository;
import java.security.Principal;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/safety")
public class SafetyController {
    private final ReportRepository reports;
    private final BlockRepository blocks;
    private final UserRepository users;

    public SafetyController(ReportRepository reports, BlockRepository blocks, UserRepository users) {
        this.reports = reports;
        this.blocks = blocks;
        this.users = users;
    }

    record ReportRequest(String targetType, String targetId, String reason) {}

    @PostMapping("/reports")
    public Report report(@RequestBody ReportRequest request, Principal principal) {
        if (request.reason() == null || request.reason().isBlank()
            || request.targetId() == null || request.targetId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Target and reason are required");
        }
        Report report = new Report();
        report.setReporterId(currentUserId(principal));
        report.setTargetType(request.targetType());
        report.setTargetId(request.targetId());
        report.setReason(request.reason().trim());
        return reports.save(report);
    }

    @PostMapping("/blocks/{blockedId}")
    public Map<String, Object> block(@PathVariable String blockedId, Principal principal) {
        String blockerId = currentUserId(principal);
        if (blockerId.equals(blockedId)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        boolean exists = blocks.findByBlockerId(blockerId).stream()
            .anyMatch(block -> block.getBlockedId().equals(blockedId));
        if (!exists) blocks.save(new Block(blockerId, blockedId));
        return Map.of("blocked", true);
    }

    @DeleteMapping("/blocks/{blockedId}")
    public Map<String, Object> unblock(@PathVariable String blockedId, Principal principal) {
        String blockerId = currentUserId(principal);
        blocks.findByBlockerId(blockerId).stream()
            .filter(block -> block.getBlockedId().equals(blockedId))
            .findFirst()
            .ifPresent(blocks::delete);
        return Map.of("blocked", false);
    }

    private String currentUserId(Principal principal) {
        if (principal == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return users.findByEmail(principal.getName()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)).getId();
    }
}
