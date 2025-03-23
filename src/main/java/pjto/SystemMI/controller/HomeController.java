package pjto.SystemMI.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/home")
    public String homePage() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = auth.getAuthorities().toString();

        if (role.contains("ROLE_ADMIN")) {
            return "redirect:/admin/home";
        } else if (role.contains("ROLE_RECRUITER")) {
            return "redirect:/home-page";
        }

        return "redirect:/login";
    }


    @GetMapping("/home-page")
    public String homePageRedirect(Model model) {
        model.addAttribute("tittle", "Dashboard");

        return "home-layout";
    }
}