package pjto.SystemMI.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Status;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.User;
import pjto.SystemMI.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public Long getIdByEmailExsist(String email) {
        return userRepository.getIdByEmailExsist(email);
    }

    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public void save(User user) {
        userRepository.save(user);
    }

    @Override
    public boolean changeUserStatus(Long userId, Status status) {
        var user = userRepository.findById(userId);
        if (user.isPresent()) {
            user.get().setStatus(status);
            userRepository.save(user.get());
            return true;
        }
        return false;
    }

    @Override
    public List<User> findAllByRole(Role role) {

        return userRepository.findAllByRole(role);
    }

    @Override
    public void registerUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Long getIdByPhone(String phone) {
        return userRepository.getIdByPhone(phone);
    }

    @Override
    public User findById(long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public Status getStatusById(long id) {
        return userRepository.getStatusById(id);
    }

    @Override
    public long getIdByEmail(String email) {
        return userRepository.getIdByEmail(email);
    }

    @Override
    public Page<User> findUsers(String search, Role role, Pageable pageable) {
        return userRepository.findUsers(search, role, pageable);
    }

    @Override
    public Optional<User> findByIdop(long id) {
        return userRepository.findById(id);
    }

    @Override
    public int updatePasswordById(String password, Long id) {
        return userRepository.updatePasswordById(passwordEncoder.encode(password), id);
    }

    @Override
    public int updatePasswordByUsername(String password, String username) {
        return userRepository.updatePasswordByUsername(passwordEncoder.encode(password), username);
    }

    @Override
    public boolean compareUserPassword(String username, String password) {
        return passwordEncoder.matches(password, userRepository.getPasswordByUsername(username));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public String getUsernameByEmail(String email){
        return userRepository.getUsernameByEmail(email);
    }

    @Override
    public String getUserEmailByUsername(String username) {
        return userRepository.getUserEmailByUsername(username);
    }

    @Override
    public List<User> findByRole(Role role) {
        return userRepository.findByRole(role);
    }

    @Override
    public String getFullNameByUsername(String username) {
        return userRepository.getFullNameByUsername(username);
    }
}
