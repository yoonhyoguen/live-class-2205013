package com.ync.live.common;

public final class Texts {

    private Texts() {
    }

    // 앞뒤 공백과 PostgreSQL이 저장하지 못하는 NUL 문자를 뺀다
    public static String clean(String text) {
        return text == null ? null : text.replace("\0", "").strip();
    }
}
