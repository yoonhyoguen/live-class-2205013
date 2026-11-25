package com.ync.live.live;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record SessionClosed(@JsonIgnore String code, String type) {

    public SessionClosed(String code) {
        this(code, "SESSION_CLOSED");
    }
}
