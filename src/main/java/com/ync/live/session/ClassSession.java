package com.ync.live.session;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClassSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long instructorId;
    private String title;
    private String joinCode;

    @Enumerated(EnumType.STRING)
    private SessionStatus status;

    private Instant startedAt;
    private Instant endedAt;

    public static ClassSession open(Long instructorId, String title, String joinCode) {
        ClassSession s = new ClassSession();
        s.instructorId = instructorId;
        s.title = title;
        s.joinCode = joinCode;
        s.status = SessionStatus.OPEN;
        s.startedAt = Instant.now();
        return s;
    }

    public void close() {
        status = SessionStatus.CLOSED;
        endedAt = Instant.now();
    }
}
