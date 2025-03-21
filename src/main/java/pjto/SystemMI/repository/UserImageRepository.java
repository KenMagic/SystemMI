package pjto.SystemMI.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pjto.SystemMI.model.User;
import pjto.SystemMI.model.UserImage;

import java.util.Optional;

public interface UserImageRepository extends JpaRepository<UserImage, Long> {
    Optional<UserImage> findByUser(User user);
}
