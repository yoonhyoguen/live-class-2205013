package com.ync.live.question;

import com.ync.live.user.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/instructor/api/questions/{id}")
@RequiredArgsConstructor
public class InstructorQuestionApiController {

    private final QuestionService questionService;

    @PostMapping("/answer")
    public QuestionDto answer(@PathVariable Long id, @Valid @RequestBody AnswerTextRequest request,
                              @AuthenticationPrincipal LoginUser user) {
        return questionService.answer(id, user.getId(), request.answer());
    }

    @PostMapping("/hide")
    public QuestionDto hide(@PathVariable Long id, @AuthenticationPrincipal LoginUser user) {
        return questionService.hide(id, user.getId());
    }
}
