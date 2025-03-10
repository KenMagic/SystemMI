package pjto.SystemMI.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pjto.SystemMI.service.ResetPasswordService;
import pjto.SystemMI.service.ResetTokenService;
import pjto.SystemMI.service.UserService;

@Controller
public class ResetPasswordController {
    private final ResetPasswordService resetPasswordService;
    private final UserService userService;
    private final ResetTokenService resetTokenService;

    public ResetPasswordController(ResetPasswordService resetPasswordService,
                                   UserService userService,
                                   ResetTokenService resetTokenService) {
        this.resetPasswordService = resetPasswordService;
        this.userService = userService;
        this.resetTokenService = resetTokenService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPasswordSubmit(@RequestParam String email, Model model) {

        if(userService.existsByEmail(email)) {
            resetPasswordService.processPasswordResetRequest(email);
            model.addAttribute("message", "We've sent an email with the link to reset your password.");
            model.addAttribute("isValid", true);
        } else {
            model.addAttribute("message", "The email address doesn’t exist. Please try again.");
            model.addAttribute("isValid", false);
        }

        return "forgot-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam String token, Model model) {
        model.addAttribute("isValidToken", resetTokenService.isValidToken(token) ? true : false);

        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPasswordSubmit(@RequestParam String token, @RequestParam String password, Model model) {
        if(resetPasswordService.processPasswordReset(token, password)) {
            model.addAttribute("message", "Your password has been reset successfully.");
            model.addAttribute("isValid", true);
        } else {
            model.addAttribute("message", "The link is invalid or expired. Please try again.");
            model.addAttribute("isValid", false);
        }

        return "reset-password";
    }
}
