package com.ync.live.poll;

import java.util.List;

public record PollDto(Long id, String title, PollStatus status, int revision, List<Option> options) {

    public record Option(Long id, String label, long votes) {
    }
}
