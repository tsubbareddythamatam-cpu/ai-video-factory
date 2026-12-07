package org.subbu.api;

import jakarta.validation.constraints.NotBlank;

public record ApprovalRequest(@NotBlank String idempotencyKey) {
}
