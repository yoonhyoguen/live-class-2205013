package com.ync.live.question;

import com.ync.live.common.ApiException;
import com.ync.live.common.BannedWordFilter;
import com.ync.live.live.QuestionChanged;
import com.ync.live.session.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuestionService {

    private static final Duration QUESTION_INTERVAL = Duration.ofSeconds(30);

    private final SessionService sessionService;
    private final ParticipantRepository participants;
    private final QuestionRepository questions;
    private final BannedWordFilter bannedWords;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public QuestionDto create(String code, UUID pid, String content) {
        ClassSession s = sessionService.getOpenForWrite(code);
        Participant p = participants.findForQuestion(pid, s.getId())
                .orElseThrow(SessionService::notParticipant);
        bannedWords.check(content);
        if (questions.existsByParticipantIdAndCreatedAtAfter(pid, Instant.now().minus(QUESTION_INTERVAL))) {
            throw ApiException.tooMany("TOO_MANY_QUESTIONS", "질문은 30초에 1개만 올릴 수 있습니다");
        }
        QuestionDto dto = QuestionDto.from(questions.save(Question.of(p, content)));
        publisher.publishEvent(new QuestionChanged(code, "CREATED", dto));
        return dto;
    }

    @Transactional
    public QuestionDto upvote(Long questionId, UUID pid) {
        String code = codeOf(questionId);
        ClassSession s = sessionService.getOpenForWrite(code);
        participants.findByIdAndSessionId(pid, s.getId()).orElseThrow(SessionService::notParticipant);

        if (questions.insertVote(questionId, pid) == 0) {
            throw ApiException.conflict("ALREADY_VOTED", "이미 공감했습니다");
        }
        if (questions.incrementUpvotes(questionId) == 0) {
            throw ApiException.forbidden("QUESTION_HIDDEN", "공감할 수 없는 질문입니다");
        }
        QuestionDto dto = questions.findDto(questionId);
        publisher.publishEvent(new QuestionChanged(code, "UPVOTED", dto));
        return dto;
    }

    @Transactional
    public QuestionDto answer(Long questionId, Long instructorId, String answer) {
        String code = lockOwned(questionId, instructorId);
        if (questions.markAnswered(questionId, answer, Instant.now()) == 0) {
            throw ApiException.conflict("NOT_OPEN", "이미 처리된 질문입니다");
        }
        QuestionDto dto = questions.findDto(questionId);
        publisher.publishEvent(new QuestionChanged(code, "ANSWERED", dto));
        return dto;
    }

    @Transactional
    public QuestionDto hide(Long questionId, Long instructorId) {
        String code = lockOwned(questionId, instructorId);
        if (questions.markHidden(questionId) == 0) {
            throw ApiException.conflict("ALREADY_HIDDEN", "이미 숨긴 질문입니다");
        }
        QuestionDto dto = questions.findDto(questionId);
        publisher.publishEvent(new QuestionChanged(code, "HIDDEN", dto.withoutContent()));
        return dto;
    }

    private String lockOwned(Long questionId, Long instructorId) {
        String code = codeOf(questionId);
        if (!sessionService.getOpenForWrite(code).getInstructorId().equals(instructorId)) {
            throw ApiException.forbidden("NOT_OWNER", "본인 수업의 질문만 처리할 수 있습니다");
        }
        return code;
    }

    private String codeOf(Long questionId) {
        return questions.findSessionCode(questionId)
                .orElseThrow(() -> ApiException.notFound("QUESTION_NOT_FOUND", "질문을 찾을 수 없습니다"));
    }
}
