package com.ync.live.common;

import com.ync.live.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BannedWordFilter {

    private final AppProperties props;

    public void check(String text) {
        if (props.bannedWords() == null) {
            return;
        }
        String compact = text.replaceAll("\\s", "");
        if (props.bannedWords().stream().anyMatch(compact::contains)) {
            throw ApiException.badRequest("BANNED_WORD", "사용할 수 없는 표현이 있습니다");
        }
    }
}
