package com.ync.live.question;

import com.ync.live.common.Texts;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnswerTextRequest(
        @NotBlank(message = "답변을 입력하세요")
        @Size(max = 500, message = "답변은 500자 이하로 입력하세요")
        String answer) {

    public AnswerTextRequest {
        answer = Texts.clean(answer);
    }
}
