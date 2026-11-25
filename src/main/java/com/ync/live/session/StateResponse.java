package com.ync.live.session;

import com.ync.live.poll.PollDto;
import com.ync.live.question.QuestionDto;

import java.util.List;

public record StateResponse(String title, SessionStatus status, long participants,
                            List<QuestionDto> questions, List<Long> votedIds,
                            List<PollDto> polls, List<Long> answeredPollIds) {
}
