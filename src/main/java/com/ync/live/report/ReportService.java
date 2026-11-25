package com.ync.live.report;

import com.ync.live.poll.PollReader;
import com.ync.live.session.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ReportService {

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.of("Asia/Seoul"));
    private static final Duration SLOT = Duration.ofMinutes(5);
    private static final int MAX_FILLED_SLOTS = 100;

    private final JdbcClient jdbc;
    private final SessionService sessionService;
    private final PollReader polls;

    // 개인별 데이터 없이 집계만 (익명 운영 원칙 8)
    @Transactional(readOnly = true)
    public Report of(Long sessionId, Long instructorId) {
        sessionService.getOwned(sessionId, instructorId);
        Map<Instant, Long> slots = fillEmpty(slots(sessionId));
        return new Report(summary(sessionId),
                slots.keySet().stream().map(TIME::format).toList(), List.copyOf(slots.values()),
                topQuestions(sessionId), polls.visibleOf(sessionId));
    }

    private Report.Summary summary(Long sessionId) {
        return jdbc.sql("""
                SELECT count(DISTINCT p.id) AS participants,
                       count(DISTINCT q.participant_id) AS askers,
                       count(q.id) AS questions,
                       count(q.id) FILTER (WHERE q.status = 'ANSWERED') AS answered
                FROM participant p
                LEFT JOIN question q ON q.participant_id = p.id
                WHERE p.session_id = :sid""")
                .param("sid", sessionId).query(Report.Summary.class).single();
    }

    private TreeMap<Instant, Long> slots(Long sessionId) {
        TreeMap<Instant, Long> result = new TreeMap<>();
        jdbc.sql("""
                SELECT date_bin('5 minutes', q.created_at, s.started_at) AS slot, count(*) AS cnt
                FROM question q JOIN class_session s ON s.id = q.session_id
                WHERE s.id = :sid GROUP BY slot ORDER BY slot""")
                .param("sid", sessionId)
                .query((rs, n) -> result.put(rs.getObject("slot", OffsetDateTime.class).toInstant(), rs.getLong("cnt")))
                .list();
        return result;
    }

    // 질문이 없던 구간도 0으로 보이게
    private Map<Instant, Long> fillEmpty(TreeMap<Instant, Long> slots) {
        if (slots.isEmpty()
                || Duration.between(slots.firstKey(), slots.lastKey()).dividedBy(SLOT) > MAX_FILLED_SLOTS) {
            return slots;
        }
        List<Instant> times = new ArrayList<>();
        for (Instant t = slots.firstKey(); !t.isAfter(slots.lastKey()); t = t.plus(SLOT)) {
            times.add(t);
        }
        times.forEach(t -> slots.putIfAbsent(t, 0L));
        return slots;
    }

    private List<Report.TopQuestion> topQuestions(Long sessionId) {
        return jdbc.sql("""
                SELECT content, upvotes, status FROM question
                WHERE session_id = :sid AND status <> 'HIDDEN'
                ORDER BY upvotes DESC, id LIMIT 5""")
                .param("sid", sessionId).query(Report.TopQuestion.class).list();
    }
}
