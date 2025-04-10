package pjto.SystemMI.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pjto.SystemMI.service.UserService;

import java.security.Principal;

@Controller
public class HomeController {
    private final UserService userService;

    public HomeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/home")
    public String homePage(Model model, Principal principal) {
        model.addAttribute("content", "homepage");
        model.addAttribute("userFullName", userService.getFullNameByUsername(principal.getName()));

        return "home-layout";
    }
}