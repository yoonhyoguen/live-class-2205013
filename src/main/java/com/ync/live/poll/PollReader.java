package com.ync.live.poll;

import com.ync.live.poll.PollOptionRepository.OptionVotes;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PollReader {

    private final PollRepository polls;
    private final PollOptionRepository options;

    public List<PollDto> allOf(Long sessionId) {
        return toDtos(polls.findBySessionIdOrderById(sessionId));
    }

    // 작성 중인 투표는 학생에게 보이지 않는다
    public List<PollDto> visibleOf(Long sessionId) {
        return toDtos(polls.findBySessionIdAndStatusNotOrderById(sessionId, PollStatus.DRAFT));
    }

    public List<Long> answeredIds(Long sessionId, UUID pid) {
        return options.findAnsweredPollIds(sessionId, pid);
    }

    public PollDto toDto(Poll poll) {
        return toDtos(List.of(poll)).get(0);
    }

    public Optional<PollDto> closeOpenPoll(Long sessionId) {
        return polls.findBySessionIdAndStatus(sessionId, PollStatus.OPEN).map(poll -> {
            poll.close();
            polls.flush();
            return toDto(poll);
        });
    }

    private List<PollDto> toDtos(List<Poll> list) {
        if (list.isEmpty()) {
            return List.of();
        }
        Map<Long, List<OptionVotes>> votes = options.countVotes(list.stream().map(Poll::getId).toList())
                .stream().collect(Collectors.groupingBy(OptionVotes::getPollId));
        return list.stream().map(p -> new PollDto(p.getId(), p.getTitle(), p.getStatus(), p.getRevision(),
                votes.getOrDefault(p.getId(), List.of()).stream()
                        .map(v -> new PollDto.Option(v.getId(), v.getLabel(), v.getVotes())).toList())).toList();
    }
}
