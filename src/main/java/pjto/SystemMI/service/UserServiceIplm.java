package pjto.SystemMI.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Role;
import pjto.SystemMI.model.User;
import pjto.SystemMI.repository.UserRepository;
import pjto.SystemMI.service.PasswordGeneratorRandom;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceIplm implements UserService {


    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public UserServiceIplm(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }


    @Override
    public void save(User user) {
        userRepository.save(user);

    }

    @Override
    public void registerUser(User user) {
        int num = 1;
        PasswordGeneratorRandom passwordGeneratorRandom = new PasswordGeneratorRandom();
        String baseUsername = passwordGeneratorRandom.generateUsername(user.getFullName());
        String username = baseUsername;

        while (userRepository.findByUsername(username).isPresent()) {
            username = baseUsername + num;
            num++;
        }

        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
    }


    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User findById(long id) {
        return userRepository.findById(id).orElse(null);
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
    public Optional<User> findByEmail(String email) {
        return userRepository.findUserByEmail(email);
    }

}
