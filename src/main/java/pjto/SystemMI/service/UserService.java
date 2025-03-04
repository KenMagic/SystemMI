package pjto.SystemMI.service;

import pjto.SystemMI.model.User;

import java.util.List;

public interface UserService  {
    public void save(User user);
    public void registerUser(User user);
    public List<User> findAll();
    public User findById(long id);
}
