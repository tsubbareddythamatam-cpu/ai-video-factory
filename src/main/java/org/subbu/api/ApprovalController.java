package org.subbu.api;

import jakarta.validation.Valid;
import org.subbu.domain.ContentApproval;
import org.subbu.service.ApprovalService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ApprovalController {
    private final ApprovalService approvals;

    public ApprovalController(ApprovalService approvals) {
        this.approvals = approvals;
    }

    @PostMapping("/videos/{videoProjectId}/approvals")
    public ContentApproval request(
            @PathVariable UUID videoProjectId,
            @Valid @RequestBody ApprovalRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return approvals.request(videoProjectId, request.idempotencyKey(), user.getUsername());
    }

    @GetMapping("/approvals")
    public List<ContentApproval> pending() {
        return approvals.pending();
    }

    @PostMapping("/approvals/{approvalId}/decision")
    public ContentApproval decide(
            @PathVariable UUID approvalId,
            @Valid @RequestBody ApprovalDecisionRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return approvals.decide(approvalId, request.decision(), request.notes(), user.getUsername());
    }
}
