package com.ync.live.session;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sessions/{code}")
@RequiredArgsConstructor
public class SessionApiController {

    private final SessionService sessionService;

    @PostMapping("/join")
    @ResponseStatus(HttpStatus.CREATED)
    public JoinResponse join(@PathVariable String code, @Valid @RequestBody JoinRequest request) {
        return sessionService.join(code, request.nickname());
    }

    @GetMapping("/state")
    public StateResponse state(@PathVariable String code,
                               @RequestHeader("X-Participant-Id") UUID participantId) {
        return sessionService.studentState(code, participantId);
    }
}
