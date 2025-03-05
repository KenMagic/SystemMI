package pjto.SystemMI.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import pjto.SystemMI.service.UserService;

@Controller
@RequestMapping("/admin")
public class AdminController {
@Autowired
UserService userService;
    @GetMapping("/home")
    public String adminPage(Model model) {
        model.addAttribute("message", "Welcome Admin!");
        return "admin";
    }
    @GetMapping("/view-users")
    public String findall(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("message", "list user only role Admin!");
        return "view-user";
    }
    @GetMapping("/user-detail/{id}")
    public String viewUserDetail(@PathVariable("id") Long id, Model model) {

        model.addAttribute("user",userService.findById(id));

    return "user-detail";
    }
    @GetMapping("/sidebar")
public String sidebar(Model model) {
        return "tasbar-home";
    }
}
