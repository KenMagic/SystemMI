package pjto.SystemMI.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/home")
    public String homePage() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = auth.getAuthorities().toString();

        if (role.contains("ROLE_ADMIN")) {
            return "redirect:/admin";
        } else if (role.contains("ROLE_USER")) {
            return "redirect:/user";
        }

        return "redirect:/login";
    }
}
