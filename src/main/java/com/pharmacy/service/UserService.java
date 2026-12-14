package com.pharmacy.service;

import com.pharmacy.model.Customer;
import com.pharmacy.model.User;
import com.pharmacy.repository.CustomerRepository;
import com.pharmacy.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(String name, String email, String rawPassword, String phone, String role) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setPhone(phone);
        user.setRole(role == null || role.isBlank() ? "CUSTOMER" : role.toUpperCase());
        User saved = userRepository.save(user);

        if ("CUSTOMER".equalsIgnoreCase(saved.getRole())) {
            String[] parts = name.trim().split("\\s+", 2);
            Customer c = new Customer();
            c.setUser(saved);
            c.setFirstName(parts[0]);
            c.setLastName(parts.length > 1 ? parts[1] : "");
            c.setEmail(saved.getEmail());
            c.setPhone(saved.getPhone());
            c.setLoyaltyPoints(0);
            customerRepository.save(c);
        }
        return saved;
    }

    public List<User> findAll() { return userRepository.findAll(); }
    public Optional<User> findByEmail(String email) { return userRepository.findByEmail(email); }

    @Transactional
    public void updateRole(Long userId, String role) {
        User user = userRepository.findById(userId).orElseThrow();
        user.setRole(role.toUpperCase());
        userRepository.save(user);
    }
}
