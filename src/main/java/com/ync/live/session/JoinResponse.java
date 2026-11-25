package com.ync.live.session;

import java.util.UUID;

public record JoinResponse(UUID participantId, String code) {
}
