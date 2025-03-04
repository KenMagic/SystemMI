package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pjto.SystemMI.model.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    Optional<User> findById(Long id);
}

