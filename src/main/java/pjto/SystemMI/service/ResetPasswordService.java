package pjto.SystemMI.service;

import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.ResetToken;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ResetPasswordService {
    private final EmailService emailService;
    private final UserService userService;
    private final ResetTokenService resetTokenService;

    public ResetPasswordService(EmailService emailService,
                                UserService userService,
                                ResetTokenService resetTokenService) {
        this.emailService = emailService;
        this.userService = userService;
        this.resetTokenService = resetTokenService;
    }

    //TODO: CHANGE TO FULLNAME INSTEAD OF USERNAME
    public void processPasswordResetRequest(String email) {
        String newTokenString = generateRandomToken();
        String username = userService.getUsernameByEmail(email);

        resetTokenService.save(new ResetToken(newTokenString,
                LocalDateTime.now().plusHours(24),
                userService.getIdByEmail(email)));

        try{
            emailService.sendResetPasswordEmail(email, username, newTokenString);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    public boolean processPasswordReset(String token, String newPassword) {
        if (resetTokenService.isValidToken(token)) {
            int result = userService.updatePasswordById(newPassword, resetTokenService.findByToken(token).getUserId());
            resetTokenService.deleteByToken(token);
            return result == 1;
        }

        return false;
    }

    private String generateRandomToken() {
        String token;

        do {
            token = UUID.randomUUID().toString();
        } while (resetTokenService.existsByToken(token)); //Make sure that there is no collision (unlikely)

        return token;
    }
}
