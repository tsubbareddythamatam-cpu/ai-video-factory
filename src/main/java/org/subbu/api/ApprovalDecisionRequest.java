package org.subbu.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ApprovalDecisionRequest(
        @NotBlank
        @Pattern(regexp = "APPROVE|REJECT", message = "decision must be APPROVE or REJECT")
        String decision,
        String notes) {
}
