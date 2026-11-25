package com.ync.live.poll;

import com.ync.live.common.ApiException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Poll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;
    private String title;

    @Enumerated(EnumType.STRING)
    private PollStatus status;

    private int revision;
    private Instant openedAt;
    private Instant closedAt;

    public static Poll draft(Long sessionId, String title) {
        Poll p = new Poll();
        p.sessionId = sessionId;
        p.title = title;
        p.status = PollStatus.DRAFT;
        return p;
    }

    public void open() {
        requireStatus(PollStatus.DRAFT, "작성 중인 투표만 시작할 수 있습니다");
        status = PollStatus.OPEN;
        openedAt = Instant.now();
        revision++;
    }

    public void close() {
        requireStatus(PollStatus.OPEN, "진행 중인 투표만 마감할 수 있습니다");
        status = PollStatus.CLOSED;
        closedAt = Instant.now();
        revision++;
    }

    public void answered() {
        revision++;
    }

    private void requireStatus(PollStatus expected, String message) {
        if (status != expected) {
            throw ApiException.conflict("INVALID_POLL_STATUS", message);
        }
    }
}
