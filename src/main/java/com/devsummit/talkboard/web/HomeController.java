package com.devsummit.talkboard.web;

import com.devsummit.talkboard.user.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CurrentUserService currentUserService;

    public HomeController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    @GetMapping("/")
    public String home(Model model) {
        currentUserService.currentDetails()
                .ifPresent(d -> model.addAttribute("userDisplayName", d.getDisplayName()));
        return "home";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
