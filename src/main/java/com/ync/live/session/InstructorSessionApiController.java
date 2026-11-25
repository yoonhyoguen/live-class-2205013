package com.ync.live.session;

import com.ync.live.user.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/instructor/api/sessions")
@RequiredArgsConstructor
public class InstructorSessionApiController {

    private final SessionService sessionService;

    @GetMapping("/{id}/state")
    public StateResponse state(@AuthenticationPrincipal LoginUser user, @PathVariable Long id) {
        return sessionService.instructorState(id, user.getId());
    }
}
