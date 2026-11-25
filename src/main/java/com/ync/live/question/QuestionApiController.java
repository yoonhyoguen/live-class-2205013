package com.ync.live.question;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class QuestionApiController {

    private final QuestionService questionService;

    @PostMapping("/sessions/{code}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionDto create(@PathVariable String code,
                              @RequestHeader("X-Participant-Id") UUID participantId,
                              @Valid @RequestBody QuestionRequest request) {
        return questionService.create(code, participantId, request.content());
    }

    @PostMapping("/questions/{id}/upvote")
    public QuestionDto upvote(@PathVariable Long id,
                              @RequestHeader("X-Participant-Id") UUID participantId) {
        return questionService.upvote(id, participantId);
    }
}
