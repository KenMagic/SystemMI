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


            return "redirect:/home-page";


    }


    @GetMapping("/home-page")
    public String homePageRedirect(Model model) {
        model.addAttribute("tittle", "Dashboard");

        return "home-layout";
    }
}