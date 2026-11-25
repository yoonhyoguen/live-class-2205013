package com.ync.live.report;

import com.ync.live.poll.PollDto;

import java.util.List;

public record Report(Summary summary, List<String> slotLabels, List<Long> slotCounts,
                     List<TopQuestion> topQuestions, List<PollDto> polls) {

    public record Summary(long participants, long askers, long questions, long answered) {

        public long askerRate() {
            return participants == 0 ? 0 : Math.round(askers * 100.0 / participants);
        }

        public long answerRate() {
            return questions == 0 ? 0 : Math.round(answered * 100.0 / questions);
        }
    }

    public record TopQuestion(String content, int upvotes, String status) {
    }
}
