package com.ync.live.session;

import com.ync.live.common.ApiException;
import com.ync.live.common.BannedWordFilter;
import com.ync.live.live.ParticipantsChanged;
import com.ync.live.live.PollChanged;
import com.ync.live.live.Presence;
import com.ync.live.live.SessionClosed;
import com.ync.live.poll.PollReader;
import com.ync.live.question.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final ClassSessionRepository sessions;
    private final ParticipantRepository participants;
    private final QuestionRepository questions;
    private final PollReader polls;
    private final BannedWordFilter bannedWords;
    private final ApplicationEventPublisher publisher;
    private final Presence presence;

    @Transactional
    public ClassSession open(Long instructorId, String title) {
        String code;
        do {
            code = String.format("%06d", RANDOM.nextInt(1_000_000));
        } while (sessions.existsByJoinCode(code));
        return sessions.save(ClassSession.open(instructorId, title, code));
    }

    @Transactional
    public JoinResponse join(String code, String nickname) {
        ClassSession s = requireOpen(sessions.findByCodeExclusive(code));
        bannedWords.check(nickname);
        Participant p = participants.saveAndFlush(Participant.join(s.getId(), nickname));
        publisher.publishEvent(new ParticipantsChanged(code, participants.countBySessionId(s.getId())));
        return new JoinResponse(p.getId(), code);
    }

    // P4. 진행 중인 쓰기가 끝난 뒤 종료하고, 열린 투표도 함께 마감
    @Transactional
    public void close(Long sessionId, Long instructorId) {
        String code = codeOwnedBy(sessionId, instructorId);
        ClassSession s = requireOpen(sessions.findByCodeExclusive(code));
        polls.closeOpenPoll(s.getId())
                .ifPresent(poll -> publisher.publishEvent(new PollChanged(code, "CLOSED", poll)));
        s.close();
        publisher.publishEvent(new SessionClosed(code));
    }

    // B1. 트랜잭션이 끝날 때까지 세션 행을 공유 잠금
    @Transactional
    public ClassSession getOpenForWrite(String code) {
        return requireOpen(sessions.findByCodeForWrite(code));
    }

    @Transactional(readOnly = true)
    public List<ClassSession> listOf(Long instructorId) {
        return sessions.findByInstructorIdOrderByIdDesc(instructorId);
    }

    // 잠금 전에 엔티티를 읽으면 옛 상태가 남을 수 있어 코드만 조회
    @Transactional(readOnly = true)
    public String codeOwnedBy(Long sessionId, Long instructorId) {
        return sessions.findCodeOwnedBy(sessionId, instructorId).orElseThrow(SessionService::notFound);
    }

    @Transactional(readOnly = true)
    public ClassSession getOwned(Long sessionId, Long instructorId) {
        return sessions.findById(sessionId)
                .filter(s -> s.getInstructorId().equals(instructorId))
                .orElseThrow(SessionService::notFound);
    }

    // L7. 학생 스냅샷: 숨긴 질문 제외 (B8)
    @Transactional(readOnly = true)
    public StateResponse studentState(String code, UUID participantId) {
        ClassSession s = sessions.findByJoinCode(code).orElseThrow(SessionService::notFound);
        participants.findByIdAndSessionId(participantId, s.getId())
                .orElseThrow(SessionService::notParticipant);
        return new StateResponse(s.getTitle(), s.getStatus(), participants.countBySessionId(s.getId()),
                presence.of(s.getJoinCode()),
                questions.findVisible(s.getId()), questions.findVotedIds(s.getId(), participantId),
                polls.visibleOf(s.getId()), polls.answeredIds(s.getId(), participantId));
    }

    @Transactional(readOnly = true)
    public StateResponse instructorState(Long sessionId, Long instructorId) {
        ClassSession s = getOwned(sessionId, instructorId);
        return new StateResponse(s.getTitle(), s.getStatus(), participants.countBySessionId(s.getId()),
                presence.of(s.getJoinCode()),
                questions.findAllOf(s.getId()), List.of(),
                polls.allOf(s.getId()), List.of());
    }

    public static ApiException notParticipant() {
        return ApiException.forbidden("NOT_PARTICIPANT", "이 수업의 참여자가 아닙니다");
    }

    private static ClassSession requireOpen(Optional<ClassSession> found) {
        ClassSession s = found.orElseThrow(SessionService::notFound);
        if (s.getStatus() != SessionStatus.OPEN) {
            throw ApiException.forbidden("SESSION_CLOSED", "종료된 수업입니다");
        }
        return s;
    }

    private static ApiException notFound() {
        return ApiException.notFound("SESSION_NOT_FOUND", "수업을 찾을 수 없습니다");
    }
}
