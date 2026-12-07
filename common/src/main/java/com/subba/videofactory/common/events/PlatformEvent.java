package com.subba.videofactory.common.events;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

public record PlatformEvent(
        UUID eventId,
        String type,
        UUID workflowId,
        Instant timestamp,
        JsonNode payload) {
    public PlatformEvent {
        if (eventId == null || type == null || type.isBlank() || timestamp == null || payload == null) {
            throw new IllegalArgumentException("Event id, type, timestamp and payload are required");
        }
    }
}
