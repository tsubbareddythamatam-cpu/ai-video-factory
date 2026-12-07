package com.subba.videofactory.common.events;

import java.util.List;

public final class EventTopics {
    public static final String WORKFLOW_COMMANDS = "workflow.commands";
    public static final String AGENT_TASKS = "agent.tasks";
    public static final String AGENT_RESULTS = "agent.results";
    public static final String CONTENT_EVENTS = "content.events";
    public static final String COST_EVENTS = "cost.events";
    public static final String PUBLISHING_EVENTS = "publishing.events";
    public static final String ANALYTICS_EVENTS = "analytics.events";

    private EventTopics() {
    }

    public static List<String> all() {
        return List.of(WORKFLOW_COMMANDS, AGENT_TASKS, AGENT_RESULTS, CONTENT_EVENTS,
                COST_EVENTS, PUBLISHING_EVENTS, ANALYTICS_EVENTS);
    }
}
