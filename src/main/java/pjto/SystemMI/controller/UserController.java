package pjto.SystemMI.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserController {

    @GetMapping("/user")
    public String userPage(Model model) {
        model.addAttribute("message", "Welcome User!");
        return "user"; // Hiển thị trang user.html
    }

}
