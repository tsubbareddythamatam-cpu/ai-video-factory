package org.subbu.service;

import org.subbu.domain.CopyrightCheck;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class CopyrightCheckService {
    private static final RowMapper<CopyrightCheck> CHECK_MAPPER = CopyrightCheckService::mapCheck;

    private final JdbcTemplate jdbc;

    public CopyrightCheckService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public CopyrightCheck record(UUID videoProjectId, String status, String evidence, String checkedBy) {
        Integer projectCount = jdbc.queryForObject(
                "SELECT count(*) FROM video_project WHERE id = ?",
                Integer.class,
                videoProjectId);
        if (projectCount == null || projectCount == 0) {
            throw new ResponseStatusException(NOT_FOUND, "Video project not found");
        }
        jdbc.update(
                """
                INSERT INTO copyright_check (video_project_id, status, evidence, checked_by)
                VALUES (?, ?, ?, ?)
                """,
                videoProjectId, status, evidence, checkedBy);
        return jdbc.query(
                """
                SELECT * FROM copyright_check
                WHERE video_project_id = ?
                ORDER BY checked_at DESC, id DESC
                LIMIT 1
                """,
                CHECK_MAPPER,
                videoProjectId).getFirst();
    }

    public CopyrightCheck latest(UUID videoProjectId) {
        try {
            return jdbc.query(
                    """
                    SELECT * FROM copyright_check
                    WHERE video_project_id = ?
                    ORDER BY checked_at DESC, id DESC
                    LIMIT 1
                    """,
                    CHECK_MAPPER,
                    videoProjectId).stream().findFirst().orElseThrow(
                    () -> new ResponseStatusException(NOT_FOUND, "Copyright check not found"));
        } catch (EmptyResultDataAccessException exception) {
            throw new ResponseStatusException(NOT_FOUND, "Copyright check not found");
        }
    }

    private static CopyrightCheck mapCheck(ResultSet result, int row) throws SQLException {
        return new CopyrightCheck(
                result.getObject("id", UUID.class),
                result.getObject("video_project_id", UUID.class),
                result.getString("status"),
                result.getString("evidence"),
                result.getString("checked_by"),
                result.getTimestamp("checked_at").toInstant());
    }
}
