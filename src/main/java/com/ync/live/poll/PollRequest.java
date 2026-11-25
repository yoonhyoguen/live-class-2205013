package com.ync.live.poll;

import com.ync.live.common.Texts;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PollRequest(
        @NotBlank(message = "투표 질문을 입력하세요")
        @Size(max = 100, message = "투표 질문은 100자 이하로 입력하세요")
        String title,

        @NotNull(message = "선택지를 입력하세요")
        @Size(min = 2, max = 5, message = "선택지는 2~5개로 입력하세요")
        List<@NotBlank(message = "빈 선택지가 있습니다")
             @Size(max = 50, message = "선택지는 50자 이하로 입력하세요") String> options) {

    public PollRequest {
        title = Texts.clean(title);
        options = options == null ? null : options.stream().map(Texts::clean).toList();
    }
}
