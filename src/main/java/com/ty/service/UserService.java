package com.ty.service;

import com.ty.entity.User;
import com.ty.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User createUser(User user) {
        return userRepository.save(user);
    }
    
    public User findUserById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }

    public boolean isAdmin(Long userId) {
        User user = findUserById(userId);
        return user != null && "ROLE_ADMIN".equals(user.getRole());
    }
   
    public String getUserRole(Long userId) {
        User user = findUserById(userId);  // ✅ FIXED
        return user != null ? user.getRole() : null;
    }

    // Remove duplicate method - not needed
    // public User getUserById(Long userId) { ... }
}
