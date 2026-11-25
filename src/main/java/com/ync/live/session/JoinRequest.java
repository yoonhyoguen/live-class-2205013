package com.ync.live.session;

import com.ync.live.common.Texts;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinRequest(
        @NotBlank(message = "닉네임을 입력하세요")
        @Size(max = 20, message = "닉네임은 20자 이하로 입력하세요")
        String nickname) {

    public JoinRequest {
        nickname = Texts.clean(nickname);
    }
}
