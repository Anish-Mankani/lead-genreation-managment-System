package com.lgms.leadmanagementsystem.auth.service;

import com.lgms.leadmanagementsystem.auth.dto.LoginRequest;
import com.lgms.leadmanagementsystem.auth.dto.RegisterRequest;
import com.lgms.leadmanagementsystem.security.JwtUtil;
import com.lgms.leadmanagementsystem.user.dao.UserDao;
import com.lgms.leadmanagementsystem.user.model.User;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Service
public class UserService {
    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, String> redisTemplate;

    public UserService(UserDao userDao, PasswordEncoder passwordEncoder, JwtUtil jwtUtil,
                       RedisTemplate<String, String> redisTemplate) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.redisTemplate = redisTemplate;
    }

    public void register(RegisterRequest request) {
        userDao.findByEmail(request.email()).ifPresent(u -> {
            throw new IllegalArgumentException("Email already registered");
        });

        User user = new User(
                null,
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),
                User.Role.AGENT,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        userDao.save(user);
    }

    public String login(LoginRequest request) {
        User user = userDao.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public void updateUserRole(Long id, User.Role role) {
        userDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
        userDao.updateRole(id, role);
    }

    public String forgotPassword(String email) {
        userDao.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No account found with this email"));

        String otp = String.valueOf(100000 + new Random().nextInt(900000));
        redisTemplate.opsForValue().set("otp:" + email, otp, Duration.ofMinutes(5));

        return otp; // TEMP: returned directly since no email sending is set up yet
    }

    public void resetPassword(String email, String otp, String newPassword) {
        String storedOtp = redisTemplate.opsForValue().get("otp:" + email);

        if (storedOtp == null || !storedOtp.equals(otp)) {
            throw new IllegalArgumentException("Invalid or expired OTP");
        }

        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No account found with this email"));

        userDao.updatePassword(user.getId(), passwordEncoder.encode(newPassword));
        redisTemplate.delete("otp:" + email);
    }

    public User getCurrentUser(String email) {
        return userDao.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}