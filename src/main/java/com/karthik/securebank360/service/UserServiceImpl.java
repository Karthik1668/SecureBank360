package com.karthik.securebank360.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.karthik.securebank360.entity.AccountType;
import com.karthik.securebank360.entity.Role;
import com.karthik.securebank360.entity.User;
import com.karthik.securebank360.exception.DuplicateResourceException;
import com.karthik.securebank360.exception.ResourceNotFoundException;
import com.karthik.securebank360.repository.UserRepository;
import com.karthik.securebank360.exception.BadRequestException;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountService accountService;

    UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, AccountService accountService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountService = accountService;
    }

    @Override
    @Transactional
    public User registerUser(User user) {
        if (emailExists(user.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + user.getEmail());
        }
        user.setRole(Role.CUSTOMER);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);
        accountService.createAccount(savedUser, AccountType.SAVINGS);
        return savedUser;
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Override
    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
    @Override
    @Transactional
    public void setUpiPin(User user, String currentPassword, String rawPin) {
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("Current login password is incorrect");
        }
        user.setUpiPin(passwordEncoder.encode(rawPin));
        userRepository.save(user);
    }
    @Override
    @Transactional
    public void changePassword(User user, String currentPassword, String newPassword) {
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BadRequestException("New password must be different from your current password");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    }
