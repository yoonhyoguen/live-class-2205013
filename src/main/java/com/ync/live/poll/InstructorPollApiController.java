package com.ync.live.poll;

import com.ync.live.user.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/instructor/api")
@RequiredArgsConstructor
public class InstructorPollApiController {

    private final PollService pollService;

    @PostMapping("/sessions/{sessionId}/polls")
    @ResponseStatus(HttpStatus.CREATED)
    public PollDto create(@PathVariable Long sessionId, @AuthenticationPrincipal LoginUser user,
                          @Valid @RequestBody PollRequest request) {
        return pollService.create(sessionId, user.getId(), request);
    }

    @PostMapping("/polls/{id}/open")
    public PollDto open(@PathVariable Long id, @AuthenticationPrincipal LoginUser user) {
        return pollService.open(id, user.getId());
    }

    @PostMapping("/polls/{id}/close")
    public PollDto close(@PathVariable Long id, @AuthenticationPrincipal LoginUser user) {
        return pollService.close(id, user.getId());
    }
}
