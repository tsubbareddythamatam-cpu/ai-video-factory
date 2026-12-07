package org.subbu.domain;

import java.time.Instant;
import java.util.UUID;

public record User(UUID id, String email, String displayName, Instant createdAt) {
}
