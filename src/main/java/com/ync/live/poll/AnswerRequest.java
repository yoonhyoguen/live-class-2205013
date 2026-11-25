package com.ync.live.poll;

import jakarta.validation.constraints.NotNull;

public record AnswerRequest(@NotNull(message = "선택지를 고르세요") Long optionId) {
}
