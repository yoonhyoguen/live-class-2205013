package com.ync.live.session;

import com.ync.live.config.AppProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 종료 후 보관 기간이 지난 수업을 매일 삭제
@Slf4j
@Component
@RequiredArgsConstructor
public class RetentionJob {

    private static final String OLD = """
            (SELECT id FROM class_session
             WHERE status = 'CLOSED' AND ended_at < now() - make_interval(days => :days))""";

    private final JdbcClient jdbc;
    private final AppProperties props;

    @Scheduled(cron = "${app.retention-cron}", zone = "Asia/Seoul")
    @Transactional
    public void deleteOldSessions() {
        List<String> statements = List.of(
                "DELETE FROM poll_answer WHERE poll_id IN (SELECT id FROM poll WHERE session_id IN " + OLD + ")",
                "DELETE FROM poll_option WHERE poll_id IN (SELECT id FROM poll WHERE session_id IN " + OLD + ")",
                "DELETE FROM poll WHERE session_id IN " + OLD,
                "DELETE FROM question_vote WHERE question_id IN (SELECT id FROM question WHERE session_id IN " + OLD + ")",
                "DELETE FROM question WHERE session_id IN " + OLD,
                "DELETE FROM participant WHERE session_id IN " + OLD,
                "DELETE FROM class_session WHERE id IN " + OLD);
        int deleted = 0;
        for (String sql : statements) {
            deleted = jdbc.sql(sql).param("days", props.retentionDays()).update();
        }
        log.info("보관 기간이 지난 수업 {}개 삭제", deleted);
    }
}
