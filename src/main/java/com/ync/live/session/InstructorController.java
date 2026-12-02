package com.ync.live.session;

import com.ync.live.common.ApiException;
import com.ync.live.common.QrCode;
import com.ync.live.common.Texts;
import com.ync.live.user.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/instructor")
@RequiredArgsConstructor
public class InstructorController {

    private final SessionService sessionService;
    private final JoinUrl joinUrl;

    @GetMapping
    public String sessions(@AuthenticationPrincipal LoginUser user, Model model) {
        model.addAttribute("sessions", sessionService.listOf(user.getId()));
        return "instructor/sessions";
    }

    @PostMapping("/sessions")
    public String open(@AuthenticationPrincipal LoginUser user, @RequestParam String title,
                       RedirectAttributes redirect) {
        String trimmed = Texts.clean(title);
        if (trimmed.isEmpty() || trimmed.length() > 100) {
            redirect.addFlashAttribute("error", "수업 제목은 1~100자로 입력하세요");
            return "redirect:/instructor";
        }
        return "redirect:/instructor/sessions/" + sessionService.open(user.getId(), trimmed).getId();
    }

    @GetMapping("/sessions/{id}")
    public String board(@AuthenticationPrincipal LoginUser user, @PathVariable Long id, Model model) {
        ClassSession classSession;
        try {
            classSession = sessionService.getOwned(id, user.getId());
        } catch (ApiException e) {
            throw new ResponseStatusException(e.getStatus());
        }
        model.addAttribute("classSession", classSession);
        String url = joinUrl.get();
        model.addAttribute("joinUrl", url);
        // 찍으면 참여코드가 채워진 참여 화면이 열린다
        model.addAttribute("qr", QrCode.svg(url + "?code=" + classSession.getJoinCode()));
        return "instructor/board";
    }
}
