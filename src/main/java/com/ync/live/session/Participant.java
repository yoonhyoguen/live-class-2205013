package com.ync.live.session;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private Long sessionId;
    private String nickname;
    private Instant joinedAt;

    public static Participant join(Long sessionId, String nickname) {
        Participant p = new Participant();
        p.sessionId = sessionId;
        p.nickname = nickname;
        p.joinedAt = Instant.now();
        return p;
    }
}
