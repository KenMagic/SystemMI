package pjto.SystemMI.service;

import org.springframework.stereotype.Service;
import pjto.SystemMI.model.ResetToken;
import pjto.SystemMI.repository.ResetTokenRepository;

import java.time.LocalDateTime;

@Service
public class ResetTokenServiceImpl implements ResetTokenService {
    private final ResetTokenRepository resetTokenRepository;

    public ResetTokenServiceImpl(ResetTokenRepository resetTokenRepository) {
        this.resetTokenRepository = resetTokenRepository;
    }

    @Override
    public boolean isValidToken(String tokenString) {
        ResetToken token = findByToken(tokenString);

        if (token == null) {
            return false;
        }

        if(token.getExpirationDateTime().isBefore(LocalDateTime.now())) {
            deleteByToken(tokenString);
            return false;
        }

        return true;
    }

    @Override
    public ResetToken findByToken(String token) {
        return resetTokenRepository.findByToken(token).orElse(null);
    }

    @Override
    public boolean existsByToken(String token) {
        return resetTokenRepository.existsByToken(token);
    }

    @Override
    public long deleteByToken(String token) {
        return resetTokenRepository.deleteByToken(token);
    }

    @Override
    public void save(ResetToken resetToken) {
        resetTokenRepository.save(resetToken);
    }
}