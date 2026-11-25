package com.ync.live.poll;

import com.ync.live.common.ApiException;
import com.ync.live.live.PollChanged;
import com.ync.live.session.ClassSession;
import com.ync.live.session.ParticipantRepository;
import com.ync.live.session.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PollService {

    private final SessionService sessionService;
    private final ParticipantRepository participants;
    private final PollRepository polls;
    private final PollOptionRepository options;
    private final PollReader reader;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public PollDto create(Long sessionId, Long instructorId, PollRequest request) {
        ClassSession owned = sessionService.getOwned(sessionId, instructorId);
        sessionService.getOpenForWrite(owned.getJoinCode());

        List<String> labels = request.options();
        if (new HashSet<>(labels).size() != labels.size()) {
            throw ApiException.badRequest("DUPLICATE_OPTION", "같은 선택지가 있습니다");
        }
        Poll poll = polls.save(Poll.draft(sessionId, request.title()));
        for (int i = 0; i < labels.size(); i++) {
            options.save(PollOption.of(poll.getId(), labels.get(i), i + 1));
        }
        options.flush();
        return reader.toDto(poll);
    }

    @Transactional
    public PollDto open(Long pollId, Long instructorId) {
        String code = lockOwned(pollId, instructorId);
        Poll poll = getForUpdate(pollId);
        poll.open();
        polls.flush(); // B6. 열린 투표가 또 있으면 one_open_poll 인덱스가 거부
        return publish(code, "OPENED", poll);
    }

    @Transactional
    public PollDto close(Long pollId, Long instructorId) {
        String code = lockOwned(pollId, instructorId);
        Poll poll = getForUpdate(pollId);
        poll.close();
        polls.flush();
        return publish(code, "CLOSED", poll);
    }

    @Transactional
    public PollDto answer(Long pollId, UUID pid, Long optionId) {
        String code = codeOf(pollId);
        ClassSession s = sessionService.getOpenForWrite(code); // B1
        Poll poll = getForUpdate(pollId);
        if (poll.getStatus() != PollStatus.OPEN) { // B5
            throw ApiException.forbidden("POLL_NOT_OPEN", "진행 중인 투표가 아닙니다");
        }
        participants.findByIdAndSessionId(pid, s.getId()).orElseThrow(SessionService::notParticipant); // B2
        if (!options.existsByIdAndPollId(optionId, pollId)) {
            throw ApiException.badRequest("INVALID_OPTION", "이 투표의 선택지가 아닙니다");
        }
        if (options.insertAnswer(pollId, pid, optionId) == 0) {
            throw ApiException.conflict("ALREADY_ANSWERED", "이미 응답했습니다");
        }
        poll.answered();
        polls.flush();
        return publish(code, "RESULT", poll);
    }

    private PollDto publish(String code, String type, Poll poll) {
        PollDto dto = reader.toDto(poll);
        publisher.publishEvent(new PollChanged(code, type, dto));
        return dto;
    }

    private String lockOwned(Long pollId, Long instructorId) {
        String code = codeOf(pollId);
        if (!sessionService.getOpenForWrite(code).getInstructorId().equals(instructorId)) {
            throw ApiException.forbidden("NOT_OWNER", "본인 수업의 투표만 처리할 수 있습니다");
        }
        return code;
    }

    private Poll getForUpdate(Long pollId) {
        return polls.findForUpdate(pollId).orElseThrow(PollService::notFound);
    }

    private String codeOf(Long pollId) {
        return polls.findSessionCode(pollId).orElseThrow(PollService::notFound);
    }

    private static ApiException notFound() {
        return ApiException.notFound("POLL_NOT_FOUND", "투표를 찾을 수 없습니다");
    }
}
