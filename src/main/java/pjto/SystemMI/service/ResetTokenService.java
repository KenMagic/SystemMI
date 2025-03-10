package pjto.SystemMI.service;

import pjto.SystemMI.model.ResetToken;

public interface ResetTokenService {
    ResetToken findByToken(String token);

    boolean existsByToken(String token);

    long deleteByToken(String token);

    void save(ResetToken resetToken);

    boolean isValidToken(String tokenString);
}
