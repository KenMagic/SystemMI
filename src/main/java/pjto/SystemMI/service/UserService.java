package pjto.SystemMI.service;

import pjto.SystemMI.model.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    void save(User user);

    boolean changeUserStatus(Long userId, Status status);

    List<User> findAllByRole(Role role);

    void registerUser(User user);

    List<User> findAll();

    User findById(long id);

    public Long getIdByPhone(String phone);

    Long getIdByEmailExsist(String email);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    Status getStatusById(long id);

    long getIdByEmail(String email);

    Page<User> findUsers(String search, Role role, Pageable pageable);

    Optional<User> findByIdop(long id);

    int updatePasswordById(String password, Long id);

    int updatePasswordByUsername(String password, String username);

    boolean compareUserPassword(String username, String password);

    Optional<User> findByUsername(String username);

    String getUsernameByEmail(String email);

    String getUserEmailByUsername(String username);

    List<User> findByRole(Role role);

    String getFullNameByUsername(String username);
}