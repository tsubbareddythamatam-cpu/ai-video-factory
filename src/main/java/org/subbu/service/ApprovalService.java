package org.subbu.service;

import org.subbu.domain.ContentApproval;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class ApprovalService {
    private static final RowMapper<ContentApproval> APPROVAL_MAPPER = ApprovalService::mapApproval;

    private final JdbcTemplate jdbc;

    public ApprovalService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public ContentApproval request(UUID videoProjectId, String idempotencyKey, String requestedBy) {
        if (idempotencyKey.length() > 128) {
            throw new ResponseStatusException(CONFLICT, "Idempotency key must be at most 128 characters");
        }
        ContentApproval existing = jdbc.query(
                        "SELECT * FROM content_approval WHERE idempotency_key = ?",
                        APPROVAL_MAPPER,
                        idempotencyKey)
                .stream()
                .findFirst()
                .orElse(null);
        if (existing != null) {
            if (!existing.videoProjectId().equals(videoProjectId)) {
                throw new ResponseStatusException(
                        CONFLICT, "Idempotency key was already used for a different video");
            }
            return existing;
        }
        String videoStatus;
        try {
            videoStatus = jdbc.queryForObject(
                    "SELECT status FROM video_project WHERE id = ?",
                    String.class,
                    videoProjectId);
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(NOT_FOUND, "Video project not found");
        }
        if (!"ready".equals(videoStatus)) {
            throw new ResponseStatusException(CONFLICT, "Video must pass validation and be ready for approval");
        }
        Boolean copyrightCleared = jdbc.queryForObject(
                """
                SELECT COALESCE((
                    SELECT status = 'CLEARED'
                    FROM copyright_check
                    WHERE video_project_id = ?
                    ORDER BY checked_at DESC, id DESC
                    LIMIT 1
                ), FALSE)
                """,
                Boolean.class,
                videoProjectId);
        if (!Boolean.TRUE.equals(copyrightCleared)) {
            throw new ResponseStatusException(CONFLICT, "A cleared copyright check is required before approval");
        }

        jdbc.update(
                """
                INSERT INTO content_approval (video_project_id, idempotency_key, requested_by)
                VALUES (?, ?, ?)
                ON CONFLICT DO NOTHING
                """,
                videoProjectId, idempotencyKey, requestedBy);
        ContentApproval approval = jdbc.query(
                        "SELECT * FROM content_approval WHERE idempotency_key = ?",
                        APPROVAL_MAPPER,
                        idempotencyKey)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        CONFLICT, "This video already has a pending approval"));
        if (!approval.videoProjectId().equals(videoProjectId)) {
            throw new ResponseStatusException(
                    CONFLICT, "Idempotency key was already used for a different video");
        }
        if ("PENDING".equals(approval.status())) {
            jdbc.update(
                    """
                    UPDATE workflow
                    SET status = 'awaiting_approval', updated_at = now()
                    WHERE id = (SELECT workflow_id FROM video_project WHERE id = ?)
                    """,
                    videoProjectId);
        }
        return approval;
    }

    public List<ContentApproval> pending() {
        return jdbc.query(
                "SELECT * FROM content_approval WHERE status = 'PENDING' ORDER BY requested_at, id",
                APPROVAL_MAPPER);
    }

    @Transactional
    public ContentApproval decide(UUID approvalId, String decision, String notes, String decidedBy) {
        ContentApproval approval = find(approvalId);
        if (!"PENDING".equals(approval.status())) {
            throw new ResponseStatusException(CONFLICT, "Approval has already been decided");
        }

        int updated;
        if ("APPROVE".equals(decision)) {
            updated = jdbc.update(
                    """
                    UPDATE content_approval
                    SET status = 'APPROVED', decided_by = ?, decided_at = now(), decision_notes = ?
                    WHERE id = ? AND status = 'PENDING'
                      AND COALESCE((
                          SELECT status = 'CLEARED'
                          FROM copyright_check
                          WHERE video_project_id = content_approval.video_project_id
                          ORDER BY checked_at DESC, id DESC
                          LIMIT 1
                      ), FALSE)
                    """,
                    decidedBy, notes, approvalId);
        } else {
            updated = jdbc.update(
                    """
                    UPDATE content_approval
                    SET status = 'REJECTED', decided_by = ?, decided_at = now(), decision_notes = ?
                    WHERE id = ? AND status = 'PENDING'
                    """,
                    decidedBy, notes, approvalId);
        }
        if (updated != 1) {
            throw new ResponseStatusException(
                    CONFLICT, "Approval changed or copyright clearance is no longer valid");
        }
        jdbc.update(
                """
                UPDATE workflow
                SET status = ?, updated_at = now()
                WHERE id = (
                    SELECT vp.workflow_id
                    FROM video_project vp
                    JOIN content_approval ca ON ca.video_project_id = vp.id
                    WHERE ca.id = ?
                )
                """,
                "APPROVE".equals(decision) ? "approved" : "rejected",
                approvalId);
        return find(approvalId);
    }

    public ContentApproval find(UUID approvalId) {
        try {
            return jdbc.queryForObject(
                    "SELECT * FROM content_approval WHERE id = ?",
                    APPROVAL_MAPPER,
                    approvalId);
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(NOT_FOUND, "Approval not found");
        }
    }

    private static ContentApproval mapApproval(ResultSet result, int row) throws SQLException {
        return new ContentApproval(
                result.getObject("id", UUID.class),
                result.getObject("video_project_id", UUID.class),
                result.getString("status"),
                result.getString("requested_by"),
                result.getTimestamp("requested_at").toInstant(),
                result.getString("decided_by"),
                result.getTimestamp("decided_at") == null
                        ? null
                        : result.getTimestamp("decided_at").toInstant(),
                result.getString("decision_notes"));
    }
}
