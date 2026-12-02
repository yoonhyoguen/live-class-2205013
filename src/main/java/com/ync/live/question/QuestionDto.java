package com.ync.live.question;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record QuestionDto(Long id, String content, String answer, int upvotes, QuestionStatus status,
                          String nickname, int revision) {

    public static QuestionDto from(Question q) {
        return new QuestionDto(q.getId(), q.getContent(), q.getAnswer(), q.getUpvotes(), q.getStatus(),
                q.getParticipant().getNickname(), q.getRevision());
    }

    // 학생에게 숨긴 질문의 내용이 전달되지 않게 한다
    public QuestionDto withoutContent() {
        return new QuestionDto(id, null, null, upvotes, status, null, revision);
    }
}
