package net.etfbl.Project.services;

import org.springframework.security.crypto.password.PasswordEncoder;

import net.etfbl.Project.config.Errors;
import org.springframework.stereotype.Service;

import net.etfbl.Project.model.User;
import net.etfbl.Project.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User registerUser(User user) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()
                || user.getPasswordHash() == null || user.getPasswordHash().isBlank()) {
            throw Errors.badRequest("Email and password are required!");
        }
        if (userRepository.findByEmail(user.getEmail()) != null) {
            throw Errors.conflict("A user with this email already exists!");
        }
        // Never let a request body choose the id: a non-null id would update an existing user.
        user.setId(null);
        String hashedPassword = passwordEncoder.encode(user.getPasswordHash());
        user.setPasswordHash(hashedPassword);

        return userRepository.save(user);
    }

    public boolean login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email);
        if (user != null) {
            return passwordEncoder.matches(rawPassword, user.getPasswordHash());
        }
        return false;
    }

    public User save(User user) {
        return userRepository.save(user);
    }

}
