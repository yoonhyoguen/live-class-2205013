package com.ync.live.poll;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/polls")
@RequiredArgsConstructor
public class PollApiController {

    private final PollService pollService;

    @PostMapping("/{id}/answer")
    public PollDto answer(@PathVariable Long id, @RequestHeader("X-Participant-Id") UUID participantId,
                          @Valid @RequestBody AnswerRequest request) {
        return pollService.answer(id, participantId, request.optionId());
    }
}
