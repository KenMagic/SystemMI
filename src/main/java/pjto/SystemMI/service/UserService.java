package pjto.SystemMI.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.User;

import java.util.List;
import java.util.Optional;

public interface UserService  {
    public void save(User user);
    public void registerUser(User user);
    public List<User> findAll();
    public User findById(long id);
    Page<User> findUsers(String search, Role role, Pageable pageable);
   public Optional<User> findByIdop(long id);
   Optional<User> findByEmail(String email);
}
