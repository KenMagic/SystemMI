package pjto.SystemMI.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import pjto.SystemMI.service.ResetPasswordService;
import pjto.SystemMI.service.ResetTokenService;
import pjto.SystemMI.service.UserService;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Controller
public class ForgotPasswordController {
    private static final String VALID_PASSWORD_REGEX_EXP = "^(?=.*[A-Za-z])(?=.*[0-9])(?=\\S+$).{7,}$";
    private final ResetPasswordService resetPasswordService;
    private final UserService userService;
    private final ResetTokenService resetTokenService;

    public ForgotPasswordController(ResetPasswordService resetPasswordService,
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
    @ResponseBody
    public ResponseEntity<Map<String, String>> processForgotPasswordRequest(@RequestParam String email) {
        if(userService.existsByEmail(email)) {
            resetPasswordService.processPasswordResetRequest(email);

            return ResponseEntity
                    .ok()
                    .body(Map.of("successMessage", "We have sent an email with the link to reset your password."));
        } else {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("errorMessage", "Email address is either invalid or does not exist!"));
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam String token, Model model) {
        model.addAttribute("isValidToken", resetTokenService.isValidToken(token));
        model.addAttribute("token", token);
        model.addAttribute("isSuccess", false);

        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPasswordSubmit(@RequestParam String token,
                                             @RequestParam String password,
                                             @RequestParam String confirmPassword,
                                             Model model) {
        model.addAttribute("token", token);
        model.addAttribute("isValidToken", true);
        model.addAttribute("isSuccess", false);

        if (!resetTokenService.isValidToken(token)) {
            model.addAttribute("isValidToken", false);
            return "login";
        }

        if (!Pattern.matches(VALID_PASSWORD_REGEX_EXP, password)) {
            model.addAttribute("errorMessage",
                    "Password must contain at least one letter, one number, and at least seven characters long");
            return "reset-password";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorConfirmPasswordMessage",
                    "Password confirmation does not match new password!");
            return "reset-password";
        }

        if (!resetPasswordService.processPasswordReset(token, password)) {
            model.addAttribute("isValidToken", false);
        }

        model.addAttribute("isSuccess", true);

        return "login";
    }
}