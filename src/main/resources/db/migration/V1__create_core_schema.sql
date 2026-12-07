CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(320) NOT NULL UNIQUE,
    display_name VARCHAR(160) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE workflow (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES app_user(id) ON DELETE SET NULL,
    topic TEXT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'pending'
        CHECK (status IN ('pending', 'queued', 'running', 'paused', 'completed', 'failed', 'cancelled')),
    current_stage VARCHAR(64),
    checkpoint_json JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX workflow_user_created_idx ON workflow(user_id, created_at DESC);
CREATE INDEX workflow_status_created_idx ON workflow(status, created_at);

CREATE TABLE agent (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL UNIQUE,
    agent_type VARCHAR(80) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    health_status VARCHAR(32) NOT NULL DEFAULT 'unknown',
    last_heartbeat TIMESTAMPTZ
);

CREATE TABLE provider (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL UNIQUE,
    priority INTEGER NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    health_status VARCHAR(32) NOT NULL DEFAULT 'unknown',
    configuration_key VARCHAR(160),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE video_project (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    workflow_id UUID NOT NULL REFERENCES workflow(id) ON DELETE CASCADE,
    title VARCHAR(500),
    status VARCHAR(32) NOT NULL DEFAULT 'draft'
        CHECK (status IN ('draft', 'generating', 'ready', 'published', 'failed')),
    metadata_json JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX video_project_workflow_idx ON video_project(workflow_id);

CREATE TABLE upload_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    video_project_id UUID NOT NULL REFERENCES video_project(id) ON DELETE CASCADE,
    platform VARCHAR(32) NOT NULL
        CHECK (platform IN ('youtube', 'instagram', 'facebook', 'tiktok')),
    remote_id VARCHAR(256),
    url TEXT,
    status VARCHAR(32) NOT NULL DEFAULT 'pending'
        CHECK (status IN ('pending', 'scheduled', 'uploading', 'published', 'failed')),
    scheduled_at TIMESTAMPTZ,
    published_at TIMESTAMPTZ,
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX upload_history_project_idx ON upload_history(video_project_id, created_at DESC);

CREATE TABLE analytics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    video_project_id UUID NOT NULL REFERENCES video_project(id) ON DELETE CASCADE,
    upload_history_id UUID REFERENCES upload_history(id) ON DELETE SET NULL,
    recorded_at TIMESTAMPTZ NOT NULL,
    impressions BIGINT NOT NULL DEFAULT 0 CHECK (impressions >= 0),
    click_through_rate DOUBLE PRECISION NOT NULL DEFAULT 0 CHECK (click_through_rate >= 0),
    average_view_duration_millis BIGINT NOT NULL DEFAULT 0 CHECK (average_view_duration_millis >= 0),
    watch_time_millis BIGINT NOT NULL DEFAULT 0 CHECK (watch_time_millis >= 0),
    subscribers_gained BIGINT NOT NULL DEFAULT 0,
    engagement_count BIGINT NOT NULL DEFAULT 0 CHECK (engagement_count >= 0),
    UNIQUE (upload_history_id, recorded_at)
);
CREATE INDEX analytics_project_recorded_idx ON analytics(video_project_id, recorded_at DESC);
