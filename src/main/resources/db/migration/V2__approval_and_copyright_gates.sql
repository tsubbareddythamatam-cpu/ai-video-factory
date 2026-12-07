ALTER TABLE workflow
    DROP CONSTRAINT workflow_status_check;

ALTER TABLE workflow
    ADD CONSTRAINT workflow_status_check
        CHECK (status IN (
            'pending', 'queued', 'running', 'paused', 'awaiting_approval',
            'approved', 'rejected', 'completed', 'failed', 'cancelled'
        ));

CREATE TABLE copyright_check (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    video_project_id UUID NOT NULL REFERENCES video_project(id) ON DELETE CASCADE,
    status VARCHAR(16) NOT NULL
        CHECK (status IN ('PENDING', 'CLEARED', 'BLOCKED')),
    evidence TEXT NOT NULL,
    checked_by VARCHAR(160) NOT NULL,
    checked_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX copyright_check_latest_idx ON copyright_check(video_project_id, checked_at DESC);

CREATE TABLE content_approval (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    video_project_id UUID NOT NULL REFERENCES video_project(id) ON DELETE CASCADE,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    requested_by VARCHAR(160) NOT NULL,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    decided_by VARCHAR(160),
    decided_at TIMESTAMPTZ,
    decision_notes TEXT,
    CHECK (
        (status = 'PENDING' AND decided_by IS NULL AND decided_at IS NULL)
        OR (status IN ('APPROVED', 'REJECTED') AND decided_by IS NOT NULL AND decided_at IS NOT NULL)
    )
);
CREATE INDEX content_approval_queue_idx ON content_approval(status, requested_at);
CREATE INDEX content_approval_video_idx ON content_approval(video_project_id, requested_at DESC);
CREATE UNIQUE INDEX content_approval_one_pending_per_video_idx
    ON content_approval(video_project_id) WHERE status = 'PENDING';
