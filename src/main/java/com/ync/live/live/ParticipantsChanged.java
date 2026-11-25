package com.ync.live.live;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record ParticipantsChanged(@JsonIgnore String code, String type, long participants) {

    public ParticipantsChanged(String code, long participants) {
        this(code, "PARTICIPANTS", participants);
    }
}
