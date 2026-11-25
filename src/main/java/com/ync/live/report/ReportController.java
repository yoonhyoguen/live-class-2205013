package com.ync.live.report;

import com.ync.live.common.ApiException;
import com.ync.live.session.SessionService;
import com.ync.live.user.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final SessionService sessionService;

    @GetMapping("/instructor/sessions/{id}/report")
    public String report(@AuthenticationPrincipal LoginUser user, @PathVariable Long id, Model model) {
        try {
            model.addAttribute("classSession", sessionService.getOwned(id, user.getId()));
            model.addAttribute("report", reportService.of(id, user.getId()));
        } catch (ApiException e) {
            throw new ResponseStatusException(e.getStatus());
        }
        return "instructor/report";
    }
}
