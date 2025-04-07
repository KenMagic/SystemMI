package pjto.SystemMI.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/dashboard")
@Controller
public class DashboardController {
    @GetMapping()
    public String showPage(Model model) {
        model.addAttribute("tittle", "Dashboard");

        model.addAttribute("content", "dashboard-page");
        return "home-layout";
    }
}
