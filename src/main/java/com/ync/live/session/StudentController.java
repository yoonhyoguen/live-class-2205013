package com.ync.live.session;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class StudentController {

    @GetMapping("/")
    public String home() {
        return "redirect:/join";
    }

    @GetMapping("/join")
    public String join() {
        return "student/join";
    }

    @GetMapping("/live/{code:\\d{6}}")
    public String live(@PathVariable String code, Model model) {
        model.addAttribute("code", code);
        return "student/live";
    }
}
