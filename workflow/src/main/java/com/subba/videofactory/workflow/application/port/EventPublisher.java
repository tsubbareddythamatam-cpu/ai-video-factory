package com.subba.videofactory.workflow.application.port;

import com.subba.videofactory.common.events.PlatformEvent;

public interface EventPublisher {
    void publish(String topic, String key, PlatformEvent event);
}
