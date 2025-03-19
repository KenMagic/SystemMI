package pjto.SystemMI.service;

import pjto.SystemMI.model.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    public void save(User user);

    public void registerUser(User user);

    public List<User> findAll();

    public Long getIdByPhone(String phone);

    Long getIdByEmailExsist(String email);

    public User findById(long id);

    public User findByEmail(String email);

    public boolean existsByEmail(String email);

    public Status getStatusById(long id);

    public long getIdByEmail(String email);

    public Page<User> findUsers(String search, Role role, Pageable pageable);

    public Optional<User> findByIdop(long id);

    public int updatePasswordById(String password, Long id);
}