package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pjto.SystemMI.model.ResetToken;

import java.util.Optional;

public interface ResetTokenRepository extends JpaRepository<ResetToken, Long> {
    Optional<ResetToken> findByToken(String token);

    boolean existsByToken(String token);

    int deleteByToken(String token);
}