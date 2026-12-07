package org.subbu.service;

import org.junit.jupiter.api.Test;
import org.subbu.domain.ContentApproval;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ApprovalServiceTest {
    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final ApprovalService service = new ApprovalService(jdbc);

    @Test
    void doesNotQueueVideoBeforeItIsReady() {
        UUID videoId = UUID.randomUUID();
        when(jdbc.queryForObject(anyString(), eq(String.class), eq(videoId))).thenReturn("generating");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.request(videoId, "request-1", "operator"));

        assertEquals(409, exception.getStatusCode().value());
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void doesNotQueueVideoWithoutAnExplicitlyClearedCopyrightCheck() {
        UUID videoId = UUID.randomUUID();
        when(jdbc.queryForObject(anyString(), eq(String.class), eq(videoId))).thenReturn("ready");
        when(jdbc.queryForObject(anyString(), eq(Boolean.class), eq(videoId))).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.request(videoId, "request-2", "operator"));

        assertEquals(409, exception.getStatusCode().value());
        verify(jdbc, never()).update(anyString(), any(Object[].class));
    }

    @Test
    void rechecksCopyrightAtDecisionTimeAndRefusesApprovalWhenClearanceWasWithdrawn() {
        UUID approvalId = UUID.randomUUID();
        UUID videoId = UUID.randomUUID();
        ContentApproval pending = new ContentApproval(
                approvalId, videoId, "PENDING", "requester", Instant.now(), null, null, null);
        when(jdbc.queryForObject(anyString(), any(org.springframework.jdbc.core.RowMapper.class), eq(approvalId)))
                .thenReturn(pending);
        when(jdbc.update(
                org.mockito.ArgumentMatchers.argThat(sql -> sql.contains("ORDER BY checked_at DESC")),
                any(Object[].class)))
                .thenReturn(0);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.decide(approvalId, "APPROVE", "looks good", "operator"));

        assertEquals(409, exception.getStatusCode().value());
        verify(jdbc, never()).update(
                org.mockito.ArgumentMatchers.argThat(sql -> sql.contains("SET status = ?")),
                any(Object[].class));
    }
}
