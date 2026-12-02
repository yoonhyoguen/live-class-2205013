package com.ync.live.live;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Topics {

    public static final String SUBSCRIBE_PATTERN = "/topic/sessions/\\d{6}/(questions|polls|status)";
    private static final Pattern STATUS = Pattern.compile("/topic/sessions/(\\d{6})/status");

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

    public static String statusCode(String destination) {
        if (destination == null) return null;
        Matcher m = STATUS.matcher(destination);
        return m.matches() ? m.group(1) : null;
    }
}
