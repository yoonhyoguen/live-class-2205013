package com.ync.live.live;

public final class Topics {

    public static final String SUBSCRIBE_PATTERN = "/topic/sessions/\\d{6}/(questions|polls|status)";

    private Topics() {
    }

    public static String questions(String code) {
        return "/topic/sessions/" + code + "/questions";
    }

    public static String polls(String code) {
        return "/topic/sessions/" + code + "/polls";
    }

    public static String status(String code) {
        return "/topic/sessions/" + code + "/status";
    }
}
