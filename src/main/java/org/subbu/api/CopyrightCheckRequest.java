package org.subbu.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CopyrightCheckRequest(
        @NotBlank
        @Pattern(regexp = "CLEARED|BLOCKED", message = "status must be CLEARED or BLOCKED")
        String status,
        @NotBlank String evidence) {
}
