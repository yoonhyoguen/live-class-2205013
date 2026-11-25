package com.ync.live.live;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// 커밋된 변경만 방송한다
@Component
@RequiredArgsConstructor
public class WsRelay {

    private final SimpMessagingTemplate ws;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(QuestionChanged e) {
        ws.convertAndSend(Topics.questions(e.code()), e);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(PollChanged e) {
        ws.convertAndSend(Topics.polls(e.code()), e);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(SessionClosed e) {
        ws.convertAndSend(Topics.status(e.code()), e);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void on(ParticipantsChanged e) {
        ws.convertAndSend(Topics.status(e.code()), e);
    }
}
