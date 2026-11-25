package com.ync.live.question;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuestionRequest(
        @NotBlank(message = "질문을 입력하세요")
        @Size(max = 200, message = "질문은 200자 이하로 입력하세요")
        String content) {

    public QuestionRequest {
        content = content == null ? null : content.strip();
    }
}
