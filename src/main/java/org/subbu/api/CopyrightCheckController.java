package org.subbu.api;

import jakarta.validation.Valid;
import org.subbu.domain.CopyrightCheck;
import org.subbu.service.CopyrightCheckService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/videos/{videoProjectId}/copyright-checks")
public class CopyrightCheckController {
    private final CopyrightCheckService checks;

    public CopyrightCheckController(CopyrightCheckService checks) {
        this.checks = checks;
    }

    @PostMapping
    public CopyrightCheck record(
            @PathVariable UUID videoProjectId,
            @Valid @RequestBody CopyrightCheckRequest request,
            @AuthenticationPrincipal UserDetails user) {
        return checks.record(videoProjectId, request.status(), request.evidence(), user.getUsername());
    }

    @GetMapping("/latest")
    public CopyrightCheck latest(@PathVariable UUID videoProjectId) {
        return checks.latest(videoProjectId);
    }
}
