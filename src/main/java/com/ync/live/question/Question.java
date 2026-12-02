package com.ync.live.question;

import com.ync.live.session.Participant;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long sessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    private Participant participant;

    private String content;
    private String answer;
    private int upvotes;

    @Enumerated(EnumType.STRING)
    private QuestionStatus status;

    private int revision;
    private Instant createdAt;
    private Instant answeredAt;

    public static Question of(Participant participant, String content) {
        Question q = new Question();
        q.sessionId = participant.getSessionId();
        q.participant = participant;
        q.content = content;
        q.status = QuestionStatus.OPEN;
        q.createdAt = Instant.now();
        return q;
    }
}
