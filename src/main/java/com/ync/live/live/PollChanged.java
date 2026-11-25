package com.ync.live.live;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ync.live.poll.PollDto;

public record PollChanged(@JsonIgnore String code, String type, PollDto poll) {
}
